import polib

es_po = "services/locales/es/LC_MESSAGES/es.po"
es_mo = "services/locales/es/LC_MESSAGES/messages.mo"

us_po = "services/locales/en/LC_MESSAGES/us.po"
mo = "services/locales/en/LC_MESSAGES/messages.mo"

po = polib.pofile(es_po, encoding='utf-8')
po.save_as_mofile(es_mo)


po = polib.pofile(us_po, encoding='utf-8')
po.save_as_mofile(mo)


def verificar_mo(mo_file_path):
    try:
        mo = polib.mofile(mo_file_path)
        for entry in mo:
            print(f"msgid: {entry.msgid}")
            print(f"msgstr: {entry.msgstr}")

        print(f"Archivo {mo_file_path} cargado correctamente con UTF-8.")
    except UnicodeDecodeError as e:
        print(f"Error de codificación al cargar {mo_file_path}: {e}")
    except Exception as e:
        print(f"Ocurrió un error al cargar {mo_file_path}: {e}")


verificar_mo("services/locales/es/LC_MESSAGES/messages.mo")
print("--------------------------------------------------")
verificar_mo("services/locales/en/LC_MESSAGES/messages.mo")

