package editor.v1;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.DefaultCaret;
import java.awt.*;
import java.awt.event.*;


public class EditeurGUI extends JFrame {

    // ===== Backend =====
    private final Editeur editeur;

    // ===== Vue =====
    private final JTextArea zoneTexte;
    private JSpinner spinDebut;
    private JSpinner spinFin;
    private JTextField champInsertion;
    private final JLabel lblInfoSel;
    private final JLabel lblInfoClip;
    private final JLabel lblInfoEtat;
    private JButton btnStartRecord;
    private JButton btnStopRecord;
    private JButton btnReplay;

    // pour éviter les boucles vue <-> modèle
    private boolean enMiseAJour = false;

    /* ---------- MÉTHODES UTILITAIRES (définies en premier) ---------- */

    private static boolean isMac() { 
        return System.getProperty("os.name").toLowerCase().contains("mac"); 
    }

    private static boolean isWindows() { 
        return System.getProperty("os.name").toLowerCase().contains("win"); 
    }

    private static boolean isLinux() { 
        return System.getProperty("os.name").toLowerCase().contains("nux") ||
               System.getProperty("os.name").toLowerCase().contains("nix"); 
    }

    /** Protège les espaces/quotes pour le shell. */
    private static String shellEscape(String s) {
        return "'" + s.replace("'", "'\"'\"'") + "'";
    }

    /** Protège la chaîne pour AppleScript. */
    private static String quoteAppleScript(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    /** utilitaire de quote pour Linux (différent d'AppleScript). */
    private static String shellQuote(String s) {
        return "'" + s.replace("'", "'\"'\"'") + "'";
    }

    /* Caret "muet" : ignore toute interaction souris, n'affiche pas le curseur,
       mais laisse la sélection (posée par le code) visible en permanence. */
    static final class ReadOnlyCaret extends DefaultCaret {
        ReadOnlyCaret() {
            setVisible(false);
        }
        @Override public void mousePressed (MouseEvent e) { /* ignore */ }
        @Override public void mouseReleased(MouseEvent e) { /* ignore */ }
        @Override public void mouseClicked (MouseEvent e) { /* ignore */ }
        @Override public void mouseDragged (MouseEvent e) { /* ignore */ }
    }

    /* ---------- MÉTHODES DE LANCEMENT CONSOLE (définies avant utilisation) ---------- */

    /** Lance la console dans un nouveau processus Java qui hérite du terminal courant. */
    private void lancerConsoleDansUnNouveauProcessus() {
        String cp = System.getProperty("java.class.path");
        try {
            new ProcessBuilder("java", "-cp", cp, "editor.v1.Main")
                    .inheritIO()
                    .start();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Impossible de lancer le mode Console:\n" + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void lancerConsoleDansNouvelleFenetreMac() {
        try {
            String cp  = System.getProperty("java.class.path");
            String cwd = new java.io.File(".").getCanonicalPath();
            String mainClass = "editor.v1.Main";

            String shellCmd = "cd " + shellEscape(cwd)
                    + " ; java -cp " + shellEscape(cp) + " " + mainClass
                    + " ; echo \\n[Termine] ; read -n 1 -s -r -p \"Appuyez sur une touche...\"";

            String osa = "tell application \"Terminal\" to do script " + quoteAppleScript(shellCmd);
            new ProcessBuilder("osascript", "-e", osa).start();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Impossible d'ouvrir Terminal:\n" + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void lancerConsoleWindowsNouvelleFenetre() {
        try {
            String cp  = System.getProperty("java.class.path");
            String cwd = new java.io.File(".").getCanonicalPath();
            String mainClass = "editor.v1.Main";

            new ProcessBuilder("cmd.exe", "/c",
                    "start", "Mini-Editeur-Console",
                    "cmd.exe", "/k",
                    "cd /d \"" + cwd + "\" && java -cp \"" + cp + "\" " + mainClass + " && echo. && pause"
            ).start();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Impossible d'ouvrir la console Windows:\n" + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void lancerConsoleLinuxNouvelleFenetre() {
        try {
            String cp  = System.getProperty("java.class.path");
            String cwd = new java.io.File(".").getCanonicalPath();
            String mainClass = "editor.v1.Main";

            String gnomeCmd = "cd \"" + cwd + "\" && java -cp \"" + cp + "\" " + mainClass + "; echo; read -p \"Appuyez sur Entrée...\"";
            try {
                new ProcessBuilder("bash", "-lc", "gnome-terminal -- bash -lc " + shellQuote(gnomeCmd)).start();
                return;
            } catch (Exception ignore) { }

            new ProcessBuilder("bash", "-lc",
                    "xterm -e bash -lc " + shellQuote(gnomeCmd)).start();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Impossible d'ouvrir un terminal Linux:\n" + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    /* ---------- CONSTRUCTEUR ---------- */

    public EditeurGUI() {
        super("Mini-Éditeur de Texte - Version 2");

        // ----- Modèle (récepteur pattern Command) -----
        Buffer buffer = new Buffer();
        Selection selection = new Selection(0, 0);
        PressePapier presse = new PressePapier();
        this.editeur = new Editeur(buffer, selection, presse);

        // ----- Zone de texte principale (READ-ONLY) -----
        zoneTexte = new JTextArea(15, 60);
        zoneTexte.setEditable(false);
        zoneTexte.setFont(new Font("Consolas", Font.PLAIN, 14));
        zoneTexte.setLineWrap(true);
        zoneTexte.setWrapStyleWord(true);
        zoneTexte.setBackground(new Color(245,245,245));
        zoneTexte.setSelectionColor(new Color(180,205,255));

        // Création du caret muet
        ReadOnlyCaret caret = new ReadOnlyCaret();
        zoneTexte.setCaret(caret);
        caret.setSelectionVisible(true);

        // Bloquer interactions souris
        MouseAdapter bloqueur = new MouseAdapter() {
            @Override public void mousePressed (MouseEvent e){ e.consume(); }
            @Override public void mouseReleased(MouseEvent e){ e.consume(); }
            @Override public void mouseClicked (MouseEvent e){ e.consume(); }
            @Override public void mouseDragged (MouseEvent e){ e.consume(); }
        };
        zoneTexte.addMouseListener(bloqueur);
        zoneTexte.addMouseMotionListener(bloqueur);

        // Configurer les raccourcis globaux
        configurerRaccourcisGlobaux();

        // Encadrement + titre + scroll avec défilement
        JPanel panelCentre = new JPanel(new BorderLayout(8, 8));
        JLabel titre = new JLabel("Éditeur de Texte - Version 2 (Undo/Redo + Scripts)", SwingConstants.CENTER);
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 16f));
        panelCentre.add(titre, BorderLayout.NORTH);
        
        JScrollPane scrollTexte = new JScrollPane(zoneTexte);
        scrollTexte.setPreferredSize(new Dimension(600, 300));
        panelCentre.add(scrollTexte, BorderLayout.CENTER);
        
        // Mise à jour du message d'aide avec les raccourcis
        String toucheCmd = isMac() ? "Cmd" : "Ctrl";
        String texteAide = String.format(
            "Note : utilisez les commandes de droite ou les raccourcis %s+C, %s+X, %s+V, %s+Z, %s+Y, Shift+direction",
            toucheCmd, toucheCmd, toucheCmd, toucheCmd, toucheCmd
        );
        JLabel aide = new JLabel(texteAide);
        aide.setFont(aide.getFont().deriveFont(Font.ITALIC, 10f));
        panelCentre.add(aide, BorderLayout.SOUTH);

        // ----- Panneau de contrôle (droite) avec défilement -----
        JPanel panneauControles = new JPanel();
        panneauControles.setLayout(new BoxLayout(panneauControles, BoxLayout.Y_AXIS));
        
        // Ajouter les sections dans l'ordre d'importance
        panneauControles.add(sectionInserer());
        panneauControles.add(Box.createVerticalStrut(8));
        panneauControles.add(sectionSelection());
        panneauControles.add(Box.createVerticalStrut(8));
        panneauControles.add(sectionActions());
        panneauControles.add(Box.createVerticalStrut(8));
        panneauControles.add(sectionDeplacer());
        panneauControles.add(Box.createVerticalStrut(8));
        panneauControles.add(sectionHistorique());
        panneauControles.add(Box.createVerticalStrut(8));
        panneauControles.add(sectionScript());
        panneauControles.add(Box.createVerticalStrut(8));
        panneauControles.add(sectionMode());

        // Encapsuler dans un JScrollPane
        JScrollPane scrollControles = new JScrollPane(panneauControles);
        scrollControles.setPreferredSize(new Dimension(280, 400));
        scrollControles.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        scrollControles.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollControles.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // ----- Barre de statut (bas) -----
        JPanel status = new JPanel(new GridLayout(3,1));
        lblInfoSel  = new JLabel("Sélection : [0,0]");
        lblInfoClip = new JLabel("Presse-papiers : Vide");
        lblInfoEtat = new JLabel("État : Prêt | Undo: 0 | Redo: 0 | Enregistrement: Non");
        lblInfoSel.setFont(lblInfoSel.getFont().deriveFont(11f));
        lblInfoClip.setFont(lblInfoClip.getFont().deriveFont(11f));
        lblInfoEtat.setFont(lblInfoEtat.getFont().deriveFont(11f));
        status.setBorder(BorderFactory.createEmptyBorder(4,10,4,10));
        status.add(lblInfoSel);
        status.add(lblInfoClip);
        status.add(lblInfoEtat);

        // ----- Assemblage général -----
        setLayout(new BorderLayout(5,5));
        add(panelCentre, BorderLayout.CENTER);
        add(scrollControles, BorderLayout.EAST);
        add(status, BorderLayout.SOUTH);

        // ----- Listeners : Vue -> Modèle -----
        zoneTexte.getDocument().addDocumentListener(new DocumentListener() {
            private void sync() {
                if (enMiseAJour) return;
                Buffer b = editeur.getBuffer();
                b.supprimer(0, b.length());
                b.inserer(zoneTexte.getText(), 0);
                clampSelection();
                syncSpinnersFromSelection();
                majStatus();
            }
            @Override public void insertUpdate(DocumentEvent e) { sync(); }
            @Override public void removeUpdate(DocumentEvent e) { sync(); }
            @Override public void changedUpdate(DocumentEvent e) { sync(); }
        });

        // ----- Fenêtre -----
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        setVisible(true);

        // init affichage
        rafraichirDepuisModele();
    }

    /**
     * Configure les raccourcis clavier globaux pour l'application
     */
    private void configurerRaccourcisGlobaux() {
        JPanel contentPane = (JPanel) getContentPane();
        InputMap inputMap = contentPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = contentPane.getActionMap();

        // Définir les modificateurs selon la plateforme
        int modificateur = isMac() ? KeyEvent.META_DOWN_MASK : KeyEvent.CTRL_DOWN_MASK;

        // Raccourcis de base : Copier, Couper, Coller, Sélectionner tout
        KeyStroke copyKey = KeyStroke.getKeyStroke(KeyEvent.VK_C, modificateur);
        KeyStroke cutKey = KeyStroke.getKeyStroke(KeyEvent.VK_X, modificateur);
        KeyStroke pasteKey = KeyStroke.getKeyStroke(KeyEvent.VK_V, modificateur);
        KeyStroke selectAllKey = KeyStroke.getKeyStroke(KeyEvent.VK_A, modificateur);

        // Raccourcis Undo/Redo
        KeyStroke undoKey = KeyStroke.getKeyStroke(KeyEvent.VK_Z, modificateur);
        KeyStroke redoKey = KeyStroke.getKeyStroke(KeyEvent.VK_Y, modificateur);

        // Raccourcis Shift+direction pour déplacer la sélection
        KeyStroke shiftLeftKey = KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, KeyEvent.SHIFT_DOWN_MASK);
        KeyStroke shiftRightKey = KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, KeyEvent.SHIFT_DOWN_MASK);
        KeyStroke shiftUpKey = KeyStroke.getKeyStroke(KeyEvent.VK_UP, KeyEvent.SHIFT_DOWN_MASK);
        KeyStroke shiftDownKey = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, KeyEvent.SHIFT_DOWN_MASK);

        // Associer les KeyStroke aux actions
        inputMap.put(copyKey, "copier");
        inputMap.put(cutKey, "couper");
        inputMap.put(pasteKey, "coller");
        inputMap.put(selectAllKey, "selectAll");
        inputMap.put(undoKey, "undo");
        inputMap.put(redoKey, "redo");
        inputMap.put(shiftLeftKey, "shiftLeft");
        inputMap.put(shiftRightKey, "shiftRight");
        inputMap.put(shiftUpKey, "shiftUp");
        inputMap.put(shiftDownKey, "shiftDown");

        // Définir les actions
        actionMap.put("copier", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (editeur.getSelection().getDebut() != editeur.getSelection().getFin()) {
                    executer(new Copier(editeur));
                }
            }
        });

        actionMap.put("couper", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (editeur.getSelection().getDebut() != editeur.getSelection().getFin()) {
                    executer(new Couper(editeur));
                }
            }
        });

        actionMap.put("coller", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                executer(new Coller(editeur));
            }
        });

        actionMap.put("selectAll", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Selection s = editeur.getSelection();
                s.setDebut(0);
                s.setFin(editeur.getBuffer().length());
                rafraichirDepuisModele();
            }
        });

        actionMap.put("undo", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                executer(new Defaire(editeur.getHistorique()));
                majStatus();
            }
        });

        actionMap.put("redo", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                executer(new Refaire(editeur.getHistorique()));
                majStatus();
            }
        });

        // Actions pour Shift+direction
        actionMap.put("shiftLeft", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deplacerFinSelection(-1);
            }
        });

        actionMap.put("shiftRight", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deplacerFinSelection(1);
            }
        });

        actionMap.put("shiftUp", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deplacerDebutSelection(-1);
            }
        });

        actionMap.put("shiftDown", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deplacerDebutSelection(1);
            }
        });
    }

    /**
     * Déplace la fin de la sélection
     */
    private void deplacerFinSelection(int delta) {
        Selection sel = editeur.getSelection();
        int nouvelleFin = sel.getFin() + delta;
        int longueurTexte = editeur.getBuffer().length();
        
        if (nouvelleFin >= 0 && nouvelleFin <= longueurTexte) {
            sel.setFin(nouvelleFin);
            rafraichirDepuisModele();
        }
    }

    /**
     * Déplace le début de la sélection
     */
    private void deplacerDebutSelection(int delta) {
        Selection sel = editeur.getSelection();
        int nouveauDebut = sel.getDebut() + delta;
        int longueurTexte = editeur.getBuffer().length();
        
        if (nouveauDebut >= 0 && nouveauDebut <= longueurTexte) {
            sel.setDebut(nouveauDebut);
            rafraichirDepuisModele();
        }
    }

    /* ---------- SECTIONS UI ---------- */

    private JPanel sectionInserer() {
        JPanel p = new JPanel(new BorderLayout(4,4));
        p.setBorder(BorderFactory.createTitledBorder("Insérer"));
        champInsertion = new JTextField();
        champInsertion.setFont(champInsertion.getFont().deriveFont(11f));
        
        // Raccourci Entrée pour insérer
        champInsertion.addActionListener(_ -> actionInserer());
        
        JButton btnInserer = new JButton("Insérer");
        btnInserer.setFont(btnInserer.getFont().deriveFont(11f));
        btnInserer.addActionListener(_ -> actionInserer());
        
        p.add(champInsertion, BorderLayout.CENTER);
        p.add(btnInserer, BorderLayout.EAST);
        return p;
    }

    private JPanel sectionSelection() {
        JPanel p = new JPanel(new GridLayout(3,1,2,2));
        p.setBorder(BorderFactory.createTitledBorder("Sélection"));
        
        JPanel ligne1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        ligne1.add(new JLabel("Début:"));
        spinDebut = new JSpinner(new SpinnerNumberModel(0, 0, 0, 1));
        ((JSpinner.DefaultEditor) spinDebut.getEditor()).getTextField().setColumns(4);
        ligne1.add(spinDebut);
        
        JPanel ligne2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        ligne2.add(new JLabel("Fin:"));
        spinFin = new JSpinner(new SpinnerNumberModel(0, 0, 0, 1));
        ((JSpinner.DefaultEditor) spinFin.getEditor()).getTextField().setColumns(4);
        ligne2.add(spinFin);
        
        JButton btnAppliquer = new JButton("Appliquer");
        btnAppliquer.setFont(btnAppliquer.getFont().deriveFont(11f));
        btnAppliquer.addActionListener(_ -> actionAppliquerSelection());

        p.add(ligne1);
        p.add(ligne2);
        p.add(btnAppliquer);
        return p;
    }

    private JPanel sectionActions() {
        JPanel p = new JPanel(new GridLayout(2,2,4,4));
        p.setBorder(BorderFactory.createTitledBorder("Actions"));

        JButton btnCopier = new JButton("Copier");
        JButton btnCouper = new JButton("Couper");
        JButton btnColler = new JButton("Coller");
        JButton btnEffSel = new JButton("Effacer");
        
        btnCopier.setFont(btnCopier.getFont().deriveFont(11f));
        btnCouper.setFont(btnCouper.getFont().deriveFont(11f));
        btnColler.setFont(btnColler.getFont().deriveFont(11f));
        btnEffSel.setFont(btnEffSel.getFont().deriveFont(11f));

        btnCopier.addActionListener(_ -> executer(new Copier(editeur)));
        btnCouper.addActionListener(_ -> executer(new Couper(editeur)));
        btnColler.addActionListener(_ -> executer(new Coller(editeur)));
        btnEffSel.addActionListener(_ -> actionEffacerSelection());

        p.add(btnCopier);
        p.add(btnCouper);
        p.add(btnColler);
        p.add(btnEffSel);

        return p;
    }

    private JPanel sectionDeplacer() {
        JPanel p = new JPanel(new GridLayout(2,2,4,4));
        p.setBorder(BorderFactory.createTitledBorder("Déplacer"));

        JButton bDL = new JButton("Début←");
        JButton bDR = new JButton("Début→");
        JButton bFL = new JButton("Fin←");
        JButton bFR = new JButton("Fin→");
        
        bDL.setFont(bDL.getFont().deriveFont(11f));
        bDR.setFont(bDR.getFont().deriveFont(11f));
        bFL.setFont(bFL.getFont().deriveFont(11f));
        bFR.setFont(bFR.getFont().deriveFont(11f));

        bDL.addActionListener(_ -> deplacer(true,  -1));
        bDR.addActionListener(_ -> deplacer(true,  +1));
        bFL.addActionListener(_ -> deplacer(false, -1));
        bFR.addActionListener(_ -> deplacer(false, +1));

        p.add(bDL); p.add(bDR); p.add(bFL); p.add(bFR);
        return p;
    }

    private JPanel sectionHistorique() {
        JPanel p = new JPanel(new GridLayout(2,1,4,4));
        p.setBorder(BorderFactory.createTitledBorder("Historique"));

        JButton btnUndo = new JButton("Défaire (Ctrl+Z)");
        JButton btnRedo = new JButton("Refaire (Ctrl+Y)");
        
        btnUndo.setFont(btnUndo.getFont().deriveFont(11f));
        btnRedo.setFont(btnRedo.getFont().deriveFont(11f));

        // Mise à jour des labels selon la plateforme
        String touche = isMac() ? "Cmd" : "Ctrl";
        btnUndo.setText("Défaire (" + touche + "+Z)");
        btnRedo.setText("Refaire (" + touche + "+Y)");

        btnUndo.addActionListener(_ -> {
            executer(new Defaire(editeur.getHistorique()));
            majStatus();
        });
        
        btnRedo.addActionListener(_ -> {
            executer(new Refaire(editeur.getHistorique()));
            majStatus();
        });

        p.add(btnUndo);
        p.add(btnRedo);

        return p;
    }

    private JPanel sectionScript() {
        JPanel p = new JPanel(new GridLayout(3,1,4,4));
        p.setBorder(BorderFactory.createTitledBorder("Scripts"));

        btnStartRecord = new JButton("Démarrer Enregistrement");
        btnStopRecord = new JButton("Arrêter Enregistrement");
        btnReplay = new JButton("Rejouer Script");
        
        btnStartRecord.setFont(btnStartRecord.getFont().deriveFont(11f));
        btnStopRecord.setFont(btnStopRecord.getFont().deriveFont(11f));
        btnReplay.setFont(btnReplay.getFont().deriveFont(11f));

        // Style visuel pour l'état d'enregistrement
        btnStartRecord.setBackground(new Color(220, 255, 220));
        btnStopRecord.setBackground(new Color(255, 220, 220));
        btnReplay.setBackground(new Color(220, 220, 255));

        btnStartRecord.addActionListener(_ -> {
            executer(new DemarrerEnregistrement(editeur.getEnregistreur()));
            majBoutonsEnregistrement();
            JOptionPane.showMessageDialog(this, 
                " ENREGISTREMENT DÉMARRÉ!\n\nToutes vos actions sont maintenant enregistrées.\n" +
                "Actions enregistrées : Insertion, Copier, Couper, Coller, Déplacement", 
                "Enregistrement Actif", JOptionPane.INFORMATION_MESSAGE);
        });
        
        btnStopRecord.addActionListener(_ -> {
            int nbActions = compterActionsScript();
            executer(new ArreterEnregistrement(editeur.getEnregistreur()));
            majBoutonsEnregistrement();
            JOptionPane.showMessageDialog(this, 
                "⏹️ ENREGISTREMENT ARRÊTÉ!\n\n" + nbActions + " action(s) enregistrée(s).\n" +
                "Le script est maintenant prêt à être rejoué.", 
                "Enregistrement Terminé", JOptionPane.INFORMATION_MESSAGE);
        });
        
        btnReplay.addActionListener(_ -> {
            int nbActions = compterActionsScript();
            if (nbActions == 0) {
                JOptionPane.showMessageDialog(this, 
                    "Aucune action enregistrée!\nDémarrez d'abord l'enregistrement.", 
                    "Script Vide", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            executer(new RejouerScript(editeur.getEnregistreur()));
            JOptionPane.showMessageDialog(this, 
                "▶️ SCRIPT REJOUÉ!\n\n" + nbActions + " action(s) exécutée(s).\n" +
                "Toutes les actions enregistrées ont été rejouées.", 
                "Script Rejoué", JOptionPane.INFORMATION_MESSAGE);
        });

        p.add(btnStartRecord);
        p.add(btnStopRecord);
        p.add(btnReplay);
        
        majBoutonsEnregistrement();

        return p;
    }

    private JPanel sectionMode() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder("Interface"));
        JButton btnConsole = new JButton("Mode Console");
        btnConsole.setFont(btnConsole.getFont().deriveFont(11f));
        btnConsole.addActionListener(_ -> {
            dispose();
            if (isMac()) {
                lancerConsoleDansNouvelleFenetreMac();
            } else if (isWindows()) {
                lancerConsoleWindowsNouvelleFenetre();
            } else if (isLinux()) {
                lancerConsoleLinuxNouvelleFenetre();
            } else {
                lancerConsoleDansUnNouveauProcessus();
            }
        });
        p.add(btnConsole, BorderLayout.CENTER);
        return p;
    }

    /* ---------- ACTIONS MÉTIER ---------- */

    private void executer(Commande c) {
        c.executer();
        rafraichirDepuisModele();
        majStatus();
    }

    private void actionInserer() {
        editeur.sauvegarderEtat();
        String texte = champInsertion.getText();
        if (texte.isEmpty()) return;
        
        Selection sel = editeur.getSelection();
        Buffer b = editeur.getBuffer();
        int deb = sel.getDebut();
        int fin = sel.getFin();

        b.supprimer(deb, fin);
        b.inserer(texte, deb);

        int newPos = deb + texte.length();
        sel.setDebut(newPos);
        sel.setFin(newPos);

        rafraichirDepuisModele();
        champInsertion.setText("");
        majStatus();
    }

    private void actionAppliquerSelection() {
        int deb = (Integer) spinDebut.getValue();
        int fin = (Integer) spinFin.getValue();
        editeur.getSelection().setDebut(deb);
        editeur.getSelection().setFin(fin);
        synchroniserSelection();
        majStatus();
    }

    private void actionEffacerSelection() {
        editeur.sauvegarderEtat();
        Selection s = editeur.getSelection();
        Buffer b = editeur.getBuffer();
        b.supprimer(s.getDebut(), s.getFin());
        s.setFin(s.getDebut());
        
        rafraichirDepuisModele();
        majStatus();
    }

    private void deplacer(boolean debut, int delta) {
        new Deplacer(editeur, debut, delta).executer();
        clampSelection();
        rafraichirDepuisModele();
        majStatus();
    }

    /* ---------- GESTION DE L'ENREGISTREMENT ---------- */

    private void majBoutonsEnregistrement() {
        boolean enCours = editeur.getEnregistreur().estEnEnregistrement();
        btnStartRecord.setEnabled(!enCours);
        btnStopRecord.setEnabled(enCours);
        
        if (enCours) {
            btnStartRecord.setBackground(new Color(255, 200, 200));
            btnStopRecord.setBackground(new Color(255, 100, 100));
        } else {
            btnStartRecord.setBackground(new Color(200, 255, 200));
            btnStopRecord.setBackground(new Color(255, 220, 220));
        }
    }

    private int compterActionsScript() {
        try {
            java.lang.reflect.Field field = editeur.getEnregistreur().getClass().getDeclaredField("script");
            field.setAccessible(true);
            java.util.List<?> script = (java.util.List<?>) field.get(editeur.getEnregistreur());
            return script.size();
        } catch (Exception e) {
            return 0;
        }
    }

    /* ---------- SYNC VUE <-> MODÈLE ---------- */

    private void rafraichirDepuisModele() {
        enMiseAJour = true;
        zoneTexte.setText(editeur.getBuffer().getTexte());
        syncSpinnersFromSelection();
        synchroniserSelection();
        majStatus();
        enMiseAJour = false;
    }

    private void synchroniserSelection() {
        Selection sel = editeur.getSelection();
        int deb = Math.max(0, sel.getDebut());
        int fin = Math.min(zoneTexte.getText().length(), sel.getFin());
        if (deb > fin) { int t = deb; deb = fin; fin = t; }
        zoneTexte.select(deb, fin);
        ((DefaultCaret)zoneTexte.getCaret()).setSelectionVisible(true);
    }

    private void clampSelection() {
        Selection s = editeur.getSelection();
        int len = editeur.getBuffer().length();
        s.setDebut(Math.max(0, Math.min(len, s.getDebut())));
        s.setFin(Math.max(0, Math.min(len, s.getFin())));
    }

    private void syncSpinnersFromSelection() {
        int len = editeur.getBuffer().length();
        ((SpinnerNumberModel) spinDebut.getModel()).setMaximum(len);
        ((SpinnerNumberModel) spinFin.getModel()).setMaximum(len);

        Selection s = editeur.getSelection();
        spinDebut.setValue(Math.max(0, Math.min(len, s.getDebut())));
        spinFin.setValue(  Math.max(0, Math.min(len, s.getFin())));
    }

    private void majStatus() {
        Selection s = editeur.getSelection();
        int deb = Math.min(s.getDebut(), s.getFin());
        int fin = Math.max(s.getDebut(), s.getFin());
        lblInfoSel.setText("Sélection : [" + deb + "," + fin + "]");
        
        String clip = editeur.getPressePapier().getContenu();
        lblInfoClip.setText("Presse-papiers : " + (clip == null || clip.isEmpty() ? "Vide" : "\"" + clip + "\""));
        
        // État Version 2
        String etatEnregistrement = editeur.getEnregistreur().estEnEnregistrement() ? "ACTIF" : "Inactif";
        int nbActions = compterActionsScript();
        String etatUndo = editeur.getHistorique().peutUndo() ? "Oui" : "Non";
        String etatRedo = editeur.getHistorique().peutRedo() ? "Oui" : "Non";
        
        lblInfoEtat.setText(String.format("État: Prêt | Undo: %s | Redo: %s | Enreg: %s (%d actions)", 
            etatUndo, etatRedo, etatEnregistrement, nbActions));
        
        majBoutonsEnregistrement();
    }

    /* ---------- ENTRÉE GUI ---------- */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(EditeurGUI::new);
    }
}