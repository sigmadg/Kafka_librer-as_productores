from builtins import staticmethod
from flask import Blueprint, request
import json
from ..utils import constants

exceptions_blueprint = Blueprint("exceptions_blueprint", __name__)


class Excepciones(Exception):
    """
    Clase que contiene las funciones que validan las excepciones
    Autor: Angel Santander Desarrollador
    Ultima modificación: 3 jun
    """

    @staticmethod
    def respond_body(func):
        """
        Esta función valida que se envíe una respuesta en formato JSON
        Autor: Angel Santander Desarrollador
        Ultima modificación: 3 jun
        """

        def wrapper(*args, **kwargs):
            response = func(*args, **kwargs)
            response.mimetype = "application/json"
            return response

        return wrapper

    @staticmethod
    @exceptions_blueprint.app_errorhandler(400)
    @respond_body.__func__
    def handler_exception400(e):
        """
        Esta función se ejecuta cuando hay un error 400
        Autor: Angel Santander Desarrollador
        Ultima modificación: 3 jun
        """
        response = e.get_response()
        details = e.__getattribute__("description")
        if (
            details
            == "The browser (or proxy) sent a request that this server could not understand."
        ):
            details = constants.DETAILS_400
        response.data = json.dumps(
            {
                "code": constants.CODE_RESPONSE_ERROR_400,
                "message": constants.MESSAGE_400,
                "infoUrl": constants.INFO_ERROR_400,
                "details": [details],
            },
            ensure_ascii=False,
        )
        return response

    @staticmethod
    @exceptions_blueprint.app_errorhandler(401)
    @respond_body.__func__
    def handler_exception401(e):
        """
        Esta función se ejecuta cuando hay un error 400
        Autor: Angel Santander Desarrollador
        Ultima modificación: 3 jun
        """
        response = e.get_response()
        details = e.__getattribute__("description")
        if (
            details
            == "The server could not verify that you are authorized to access the URL requested. You either supplied the wrong credentials (e.g. a bad password), or your browser doesn't understand how to supply the credentials required."
        ):
            details = constants.DETAILS_401
        request.app_logger.error(
            "Solicitud atendida con error 401", Excepciones.__name__
        )
        response.data = json.dumps(
            {
                "code": constants.CODE_RESPONSE_ERROR_401,
                "message": constants.MESSAGE_401,
                "trackingUuid": request.app_logger.log_folio,
                "infoUrl": constants.INFO_ERROR_401,
                "details": [details],
            },
            ensure_ascii=False,
        )
        return response

    @staticmethod
    @exceptions_blueprint.app_errorhandler(404)
    @respond_body.__func__
    def handler_exception404(e):
        """
        Esta función se ejecuta cuando hay un error 404
        Autor: Angel Santander Desarrollador
        Ultima modificación: 3 jun
        """
        response = e.get_response()
        request.app_logger.error(
            "Solicitud atendida con error 404", Excepciones.__name__
        )
        response.data = json.dumps(
            {
                "code": constants.CODE_RESPONSE_ERROR_404,
                "message": constants.MESSAGE_404,
                "trackingUuid": request.app_logger.log_folio,
                "infoUrl": constants.INFO_ERROR_404,
                "details": [constants.DETAILS_404],
            },
            ensure_ascii=False,
        )
        return response

    @staticmethod
    @exceptions_blueprint.app_errorhandler(500)
    @respond_body.__func__
    def handler_exception500(err):
        """ "
        Esta función se ejecuta cuando hay un error 400
        Autor: Angel Santander Desarrollador
        Ultima modificación: 3 jun
        """
        details = err.__getattribute__("description")
        if (
            details
            == "The browser (or proxy) sent a request that this server could not understand."
        ):
            details = constants.DETAILS_500
        response = err.get_response()
        request.app_logger.error(
            f"Solicitud atendida con error 500 {err}", Excepciones.__name__
        )
        response.data = json.dumps(
            {
                "code": constants.CODE_RESPONSE_ERROR_500,
                "message": constants.MESSAGE_500,
                "trackingUuid": request.app_logger.log_folio,
                "infoUrl": constants.INFO_ERROR_500,
                "details": [details],
            },
            ensure_ascii=False,
        )
        return response
