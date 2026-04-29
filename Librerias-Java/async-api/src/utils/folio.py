from uuid import uuid4


def generar_folio()->str:
    return str(uuid4())
