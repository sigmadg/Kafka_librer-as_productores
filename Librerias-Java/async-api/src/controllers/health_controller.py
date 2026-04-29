from flask import Blueprint, make_response


from ..utils import constants, generar_folio
from ..event_environment import generate_environment
health_blueprint = Blueprint("health_blueprint", __name__)


class HealthController:
    """
    Clase que contiene la función para respondre al healthcheck
    Autor: Angel Santander Desarrollador
    Ultima modificación: 29 mayo 2022
    """

    @staticmethod
    @health_blueprint.route("/actuator/health", methods=["GET"])
    @health_blueprint.route("/status", methods=["GET"])
    def health():
        """
        Esta función responde a los helthchecks de apigee y AWS
        Autor: Angel Santander Desarrollador
        Ultima modificación: 29 mayo 2022
        """


        response = {"message": constants.HEALTH, "trackingUuid": generar_folio()}

        response = make_response(response)
        response.headers["Content-Length"] = str(len(response.data))
        response.headers["Content-Type"] = "text/html"
        response.mimetype = "application/json"
        return response, 200
