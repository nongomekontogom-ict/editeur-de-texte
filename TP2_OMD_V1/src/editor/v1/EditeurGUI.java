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

    // pour éviter les boucles vue <-> modèle
    private boolean enMiseAJour = false;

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

    public EditeurGUI() {
        super("Mini-Éditeur de Texte - Version 1");

        // ----- Modèle (récepteur pattern Command) -----
        Buffer buffer = new Buffer();
        Selection selection = new Selection(0, 0);
        PressePapier presse = new PressePapier();
        this.editeur = new Editeur(buffer, selection, presse);

        // ----- Zone de texte principale (READ-ONLY) -----
        zoneTexte = new JTextArea(18, 70);
        zoneTexte.setEditable(false);
        zoneTexte.setFont(new Font("Consolas", Font.PLAIN, 16));
        zoneTexte.setLineWrap(true);
        zoneTexte.setWrapStyleWord(true);
        zoneTexte.setBackground(new Color(245,245,245));
        zoneTexte.setSelectionColor(new Color(180,205,255));

        // création du caret muet
        ReadOnlyCaret caret = new ReadOnlyCaret();
        zoneTexte.setCaret(caret);
        // rendre la sélection visible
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

        // Configurer les raccourcis au niveau du JFrame
        configurerRaccourcisGlobaux();

        // Encadrement + titre + scroll
        JPanel panelCentre = new JPanel(new BorderLayout(8, 8));
        JLabel titre = new JLabel("Éditeur de Texte", SwingConstants.CENTER);
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 22f));
        panelCentre.add(titre, BorderLayout.NORTH);
        panelCentre.add(new JScrollPane(zoneTexte), BorderLayout.CENTER);
        
        // MODIFICATION : Note mise à jour
        String toucheCmd = isMac() ? "Cmd" : "Ctrl";
        String texteAide = String.format(
            "Note : utilisez les commandes de droite pour modifier le texte ou les raccourcis %s+C, %s+V, %s+X,Shift+←,Shift+→,Shift+↑,Shift+↓, cmd=ctrl sur Wind (%s+Z et %s+Y dans la version 2)",
            toucheCmd, toucheCmd, toucheCmd, toucheCmd, toucheCmd
            
        );
        JLabel aide = new JLabel(texteAide);
        aide.setFont(aide.getFont().deriveFont(Font.ITALIC, 11f));
        panelCentre.add(aide, BorderLayout.SOUTH);

        // ----- Panneau de contrôle (droite) -----
        JPanel panneau = new JPanel();
        panneau.setLayout(new BoxLayout(panneau, BoxLayout.Y_AXIS));
        panneau.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panneau.add(sectionInserer());
        panneau.add(Box.createVerticalStrut(10));
        panneau.add(sectionSelection());
        panneau.add(Box.createVerticalStrut(10));
        panneau.add(sectionActions());
        panneau.add(Box.createVerticalStrut(10));
        panneau.add(sectionDeplacer());
        panneau.add(Box.createVerticalStrut(10));
        panneau.add(sectionMode());

        // ----- Barre de statut (bas) -----
        JPanel status = new JPanel(new GridLayout(2,1));
        lblInfoSel  = new JLabel("Sélection : [0,0]");
        lblInfoClip = new JLabel("Presse-papiers : Vide");
        status.setBorder(BorderFactory.createEmptyBorder(6,10,6,10));
        status.add(lblInfoSel);
        status.add(lblInfoClip);

        // ----- Assemblage général -----
        setLayout(new BorderLayout(10,10));
        add(panelCentre, BorderLayout.CENTER);
        add(panneau, BorderLayout.EAST);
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
        setVisible(true);

        // init affichage
        rafraichirDepuisModele();
    }

    /**
     * Configure les raccourcis au niveau global de l'application
     */
    private void configurerRaccourcisGlobaux() {
        // Créer les actions pour les raccourcis
        Action copierAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                executer(new Copier(editeur));
            }
        };

        Action couperAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                executer(new Couper(editeur));
            }
        };

        Action collerAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                executer(new Coller(editeur));
            }
        };

        Action selectAllAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Selection s = editeur.getSelection();
                s.setDebut(0);
                s.setFin(editeur.getBuffer().length());
                rafraichirDepuisModele();
            }
        };

        // NOUVEAU : Actions pour Shift+direction
        Action shiftLeftAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deplacerFinSelection(-1);
            }
        };

        Action shiftRightAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deplacerFinSelection(1);
            }
        };

        Action shiftUpAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deplacerDebutSelection(-1);
            }
        };

        Action shiftDownAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deplacerDebutSelection(1);
            }
        };

        // Obtenir le InputMap et ActionMap de la racine
        JPanel contentPane = (JPanel) getContentPane();
        InputMap inputMap = contentPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = contentPane.getActionMap();

        // Définir les KeyStroke pour chaque raccourci
        KeyStroke copyKey = KeyStroke.getKeyStroke(KeyEvent.VK_C, 
            isMac() ? KeyEvent.META_DOWN_MASK : KeyEvent.CTRL_DOWN_MASK);
        KeyStroke cutKey = KeyStroke.getKeyStroke(KeyEvent.VK_X, 
            isMac() ? KeyEvent.META_DOWN_MASK : KeyEvent.CTRL_DOWN_MASK);
        KeyStroke pasteKey = KeyStroke.getKeyStroke(KeyEvent.VK_V, 
            isMac() ? KeyEvent.META_DOWN_MASK : KeyEvent.CTRL_DOWN_MASK);
        KeyStroke selectAllKey = KeyStroke.getKeyStroke(KeyEvent.VK_A, 
            isMac() ? KeyEvent.META_DOWN_MASK : KeyEvent.CTRL_DOWN_MASK);

        // NOUVEAU : KeyStroke pour Shift+direction
        KeyStroke shiftLeftKey = KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, KeyEvent.SHIFT_DOWN_MASK);
        KeyStroke shiftRightKey = KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, KeyEvent.SHIFT_DOWN_MASK);
        KeyStroke shiftUpKey = KeyStroke.getKeyStroke(KeyEvent.VK_UP, KeyEvent.SHIFT_DOWN_MASK);
        KeyStroke shiftDownKey = KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, KeyEvent.SHIFT_DOWN_MASK);

        // Associer les KeyStroke aux actions
        inputMap.put(copyKey, "copier");
        inputMap.put(cutKey, "couper");
        inputMap.put(pasteKey, "coller");
        inputMap.put(selectAllKey, "selectAll");
        
        // NOUVEAU : Associer Shift+direction
        inputMap.put(shiftLeftKey, "shiftLeft");
        inputMap.put(shiftRightKey, "shiftRight");
        inputMap.put(shiftUpKey, "shiftUp");
        inputMap.put(shiftDownKey, "shiftDown");

        actionMap.put("copier", copierAction);
        actionMap.put("couper", couperAction);
        actionMap.put("coller", collerAction);
        actionMap.put("selectAll", selectAllAction);
        
        // NOUVEAU : Actions pour Shift+direction
        actionMap.put("shiftLeft", shiftLeftAction);
        actionMap.put("shiftRight", shiftRightAction);
        actionMap.put("shiftUp", shiftUpAction);
        actionMap.put("shiftDown", shiftDownAction);
    }

    /**
     * NOUVEAU : Déplace la fin de la sélection (à droite)
     */
    private void deplacerFinSelection(int delta) {
        Selection sel = editeur.getSelection();
        int nouvelleFin = sel.getFin() + delta;
        int longueurTexte = editeur.getBuffer().length();
        
        // Validation des limites
        if (nouvelleFin >= 0 && nouvelleFin <= longueurTexte) {
            sel.setFin(nouvelleFin);
            rafraichirDepuisModele();
        }
    }

    /**
     * NOUVEAU : Déplace le début de la sélection (à gauche)
     */
    private void deplacerDebutSelection(int delta) {
        Selection sel = editeur.getSelection();
        int nouveauDebut = sel.getDebut() + delta;
        int longueurTexte = editeur.getBuffer().length();
        
        // Validation des limites
        if (nouveauDebut >= 0 && nouveauDebut <= longueurTexte) {
            sel.setDebut(nouveauDebut);
            rafraichirDepuisModele();
        }
    }

    /* ---------- SECTIONS UI ---------- */

    private JPanel sectionInserer() {
        JPanel p = new JPanel(new BorderLayout(6,6));
        p.setBorder(BorderFactory.createTitledBorder("Insérer du Texte"));
        JPanel centre = new JPanel(new BorderLayout(6,6));
        centre.add(new JLabel("Texte :"), BorderLayout.NORTH);
        champInsertion = new JTextField();
        
        // Ajouter un raccourci Entrée pour insérer
        champInsertion.addActionListener(_ -> actionInserer());
        
        centre.add(champInsertion, BorderLayout.CENTER);
        JButton btnInserer = new JButton("Insérer");
        btnInserer.addActionListener(_ -> actionInserer());
        p.add(centre, BorderLayout.CENTER);
        p.add(btnInserer, BorderLayout.SOUTH);
        return p;
    }

    private JPanel sectionSelection() {
        JPanel p = new JPanel();
        p.setLayout(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Définir Sélection"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);
        c.anchor = GridBagConstraints.WEST;

        int len = editeur.getBuffer().length();
        spinDebut = new JSpinner(new SpinnerNumberModel(0, 0, len, 1));
        spinFin   = new JSpinner(new SpinnerNumberModel(0, 0, len, 1));

        c.gridx=0; c.gridy=0; p.add(new JLabel("Début :"), c);
        c.gridx=1; c.gridy=0; p.add(spinDebut, c);
        c.gridx=0; c.gridy=1; p.add(new JLabel("Fin :"), c);
        c.gridx=1; c.gridy=1; p.add(spinFin, c);

        JButton btnAppliquer = new JButton("Appliquer");
        btnAppliquer.addActionListener(_ -> actionAppliquerSelection());
        c.gridx=0; c.gridy=2; c.gridwidth=2; c.fill=GridBagConstraints.HORIZONTAL;
        p.add(btnAppliquer, c);

        return p;
    }

    private void executer(Commande c) {
        try {
            c.executer();
            rafraichirDepuisModele();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Erreur lors de l'exécution: " + ex.getMessage(),
                "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel sectionActions() {
        JPanel p = new JPanel();
        p.setLayout(new GridLayout(4,1,6,6));
        p.setBorder(BorderFactory.createTitledBorder("Actions Édition"));

        JButton btnCopier = new JButton("Copier");
        JButton btnCouper = new JButton("Couper");
        JButton btnColler = new JButton("Coller");
        JButton btnEffSel = new JButton("Effacer Sélection");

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
        JPanel p = new JPanel(new GridLayout(2,2,6,6));
        p.setBorder(BorderFactory.createTitledBorder("Déplacer la sélection (comme Shift)"));

        JButton bDL = new JButton("Début ←");
        JButton bDR = new JButton("Début →");
        JButton bFL = new JButton("Fin   ←");
        JButton bFR = new JButton("Fin   →");

        bDL.addActionListener(_ -> deplacer(true,  -1));
        bDR.addActionListener(_ -> deplacer(true,  +1));
        bFL.addActionListener(_ -> deplacer(false, -1));
        bFR.addActionListener(_ -> deplacer(false, +1));

        p.add(bDL); p.add(bDR); p.add(bFL); p.add(bFR);
        return p;
    }

    private JPanel sectionMode() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder("Changer d'Interface"));
        JButton btnConsole = new JButton("Mode Console");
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

    private void actionInserer() {
        String texte = champInsertion.getText();
        if (texte == null || texte.isEmpty()) return;

        Selection sel = editeur.getSelection();
        Buffer b = editeur.getBuffer();

        int deb = sel.getDebut();
        int fin = sel.getFin();

        // Supprimer la sélection actuelle si elle existe
        if (deb != fin) {
            b.supprimer(deb, fin);
        }

        // Insérer le nouveau texte
        b.inserer(texte, deb);

        // Mettre à jour la sélection après insertion
        int newPos = deb + texte.length();
        sel.setDebut(newPos);
        sel.setFin(newPos);

        rafraichirDepuisModele();
        champInsertion.setText("");
        champInsertion.requestFocus();
    }

    private void actionAppliquerSelection() {
        try {
            int deb = (Integer) spinDebut.getValue();
            int fin = (Integer) spinFin.getValue();
            
            // Validation de la sélection
            int max = editeur.getBuffer().length();
            deb = Math.max(0, Math.min(deb, max));
            fin = Math.max(0, Math.min(fin, max));
            
            if (deb > fin) {
                int temp = deb;
                deb = fin;
                fin = temp;
            }
            
            editeur.getSelection().setDebut(deb);
            editeur.getSelection().setFin(fin);
            synchroniserSelection();
            majStatus();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, 
                "Sélection invalide", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionEffacerSelection() {
        Selection s = editeur.getSelection();
        if (s.getDebut() != s.getFin()) {
            editeur.getBuffer().supprimer(s.getDebut(), s.getFin());
            s.setFin(s.getDebut());
            rafraichirDepuisModele();
        }
    }

    private void deplacer(boolean debut, int delta) {
        new Deplacer(editeur, debut, delta).executer();
        clampSelection();
        rafraichirDepuisModele();
    }

    /* ---------- SYNC VUE <-> MODÈLE ---------- */

    private void rafraichirDepuisModele() {
        enMiseAJour = true;
        try {
            zoneTexte.setText(editeur.getBuffer().getTexte());
            syncSpinnersFromSelection();
            synchroniserSelection();
            majStatus();
        } finally {
            enMiseAJour = false;
        }
    }

    private void synchroniserSelection() {
        Selection sel = editeur.getSelection();
        int deb = Math.max(0, sel.getDebut());
        int fin = Math.min(zoneTexte.getText().length(), sel.getFin());
        
        if (deb > fin) {
            int temp = deb;
            deb = fin;
            fin = temp;
        }
        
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
        int deb = Math.max(0, Math.min(len, s.getDebut()));
        int fin = Math.max(0, Math.min(len, s.getFin()));
        
        spinDebut.setValue(deb);
        spinFin.setValue(fin);
    }

    private void majStatus() {
        Selection s = editeur.getSelection();
        int deb = Math.min(s.getDebut(), s.getFin());
        int fin = Math.max(s.getDebut(), s.getFin());
        lblInfoSel.setText("Sélection : [" + deb + "," + fin + "]");
        
        String clip = editeur.getPressePapier().getContenu();
        if (clip == null || clip.isEmpty()) {
            lblInfoClip.setText("Presse-papiers : Vide");
        } else {
            // Limiter l'affichage si trop long
            String affichage = clip.length() > 50 ? clip.substring(0, 47) + "..." : clip;
            lblInfoClip.setText("Presse-papiers : \"" + affichage + "\"");
        }
    }

    /* ---------- MÉTHODES POUR LANCER LA CONSOLE ---------- */

    private void lancerConsoleDansNouvelleFenetreMac() {
        try {
            String cp = System.getProperty("java.class.path");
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
            String cp = System.getProperty("java.class.path");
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
            String cp = System.getProperty("java.class.path");
            String cwd = new java.io.File(".").getCanonicalPath();
            String mainClass = "editor.v1.Main";

            String gnomeCmd = "cd \"" + cwd + "\" && java -cp \"" + cp + "\" " + mainClass + "; echo; read -p \"Appuyez sur Entrée...\"";
            try {
                new ProcessBuilder("bash", "-lc", "gnome-terminal -- bash -lc " + shellQuote(gnomeCmd)).start();
                return;
            } catch (Exception ignore) { }

            new ProcessBuilder("bash", "-lc", "xterm -e bash -lc " + shellQuote(gnomeCmd)).start();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Impossible d'ouvrir un terminal Linux:\n" + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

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

    /* ---------- MÉTHODES UTILITAIRES ---------- */

    private static boolean isMac() {
        return System.getProperty("os.name").toLowerCase().contains("mac");
    }

    private static boolean isWindows() {
        return System.getProperty("os.name").toLowerCase().contains("win");
    }

    private static boolean isLinux() {
        String os = System.getProperty("os.name").toLowerCase();
        return os.contains("nux") || os.contains("nix");
    }

    private static String shellEscape(String s) {
        return "'" + s.replace("'", "'\"'\"'") + "'";
    }

    private static String quoteAppleScript(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private static String shellQuote(String s) {
        return "'" + s.replace("'", "'\"'\"'") + "'";
    }

    /* ---------- Entrée GUI ---------- */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new EditeurGUI();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, 
                    "Erreur lors du lancement: " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}