import datetime
from . import folio
from flask import current_app, request
import os


def app_logger(func):
    """
    Descripcion: Agrega al objeto request actual una instancia del AppLogger
    a la que se puede acceder desde el atributo app_logger
    Ejemplo:
        from flask import request
        request.app_logger.print_log()
    Autor: Angel Santander
    :func (callable) Una funcion que se este asociada a una ruta de flask
    """

    def agregar_app_logger(*args, **kwargs):
        setattr(request, "app_logger", AppLogger(request))
        return func(*args, **kwargs)

    return agregar_app_logger


class AppLogger:
    """
    Descripcion: Clase para la impresión de logs
    Autor: Angel Santander Desarrollador
    """

    def __init__(self, current_request):
        """
        Descripcion: Clase para la impresión de logs, almacena el tiempo de instanciacion
        para que sirva como referencia del tiempo en que ocurre cada log
        Autor: Angel Santander Desarrollador
        """
        # Auxiliares para el formato de salida de logs
        self.init_time = datetime.datetime.now()
        self.log_request = str(current_request)
        self.log_folio = folio.generar_folio()

    def get_time_service(self):
        """
        Descripcion: Se calcula el tiempo que ha pasado desde que se instanció la clase
        Autor: Angel Santander Desarrollador
        """
        finish_time = datetime.datetime.now()
        total_time = (finish_time - self.init_time).microseconds / 1000
        return total_time

    def debug(self, data: str = "", clase: str = ""):
        """
        Descripcion: Imprime un mensaje informativo
        Autor: Angel Santander Desarrollador
        """
        extra = {
            "level": "INFO",
            "service": self.log_request,
            "timeservice": self.get_time_service(),
            "ip": request.headers.get("X-Forwarded-For", request.remote_addr),
            "trace": self.log_folio,
            "span": self.log_folio,
            "parent": self.log_folio,
            "pid": f"{os.getpid()}",
            "class": clase
        }
        current_app.logger.debug(data, extra=extra)

    def info(self, info, clase: str = ""):
        """
        Descripcion: Imprime un mensaje de error
        Autor: Angel Santander Desarrollador
        """
        extra = {
            "level": "INFO",
            "service": self.log_request,
            "timeservice": self.get_time_service(),
            "ip": request.headers.get("X-Forwarded-For", request.remote_addr),
            "trace": self.log_folio,
            "span": self.log_folio,
            "parent": self.log_folio,
            "pid": f"{os.getpid()}",
            "class": clase
        }
        current_app.logger.info(info, extra=extra)

    def error(self, error, clase: str = ""):
        """
        Descripcion: Imprime un mensaje de error
        Autor: Angel Santander Desarrollador
        """
        extra = {
            "level": "ERROR",
            "service": self.log_request,
            "timeservice": self.get_time_service(),
            "ip": request.headers.get("X-Forwarded-For", request.remote_addr),
            "trace": self.log_folio,
            "span": self.log_folio,
            "parent": self.log_folio,
            "pid": f"{os.getpid()}",
            "class": clase
        }
        current_app.logger.error(error, extra=extra)
