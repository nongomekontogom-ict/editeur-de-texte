from django.shortcuts import render


TOOLS = [
    {"label": "Nouveau", "shortcut": "Ctrl+N"},
    {"label": "Enregistrer", "shortcut": "Ctrl+S"},
    {"label": "Annuler", "shortcut": "Ctrl+Z"},
    {"label": "Rétablir", "shortcut": "Ctrl+Y"},
]


def home(request):
    return render(request, "interface/home.html", {"tools": TOOLS})
