# Interface web Django — Éditeur de texte

Cette version ajoute une interface web moderne en Django pour un mini éditeur de texte.

## Démarrage rapide

```bash
cd django_editor
python3 -m pip install django
python3 manage.py migrate
python3 manage.py runserver
```

Puis ouvrez `http://127.0.0.1:8000/`.

## Structure

- `editor_site/` : configuration du projet Django.
- `interface/` : application web et template de l'éditeur.
