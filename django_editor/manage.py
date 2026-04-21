#!/usr/bin/env python3
import os
import sys


def main() -> None:
    os.environ.setdefault("DJANGO_SETTINGS_MODULE", "editor_site.settings")
    try:
        from django.core.management import execute_from_command_line
    except ImportError as exc:
        raise ImportError(
            "Django n'est pas installé. Installez-le avec `pip install django`."
        ) from exc
    execute_from_command_line(sys.argv)


if __name__ == "__main__":
    main()
