import os

from flask import Blueprint, request, send_file, make_response
from pydantic import ValidationError

from ..dto import AsyncApiRequest
from ..services.async_api_service import AsyncApiService
from ..startup import get_singleton

async_api_blueprint = Blueprint('async_api_blueprint', __name__)
s3_client = get_singleton("s3_client")


class AsyncApiController:
    """
    Clase que contiene la función para respondre al healthcheck
    Autor: Angel Santander Desarrollador
    """
    @staticmethod
    @async_api_blueprint.route('/async-apis', methods=['POST'])

    def generarAsyncApi():
        """
        Esta función responde el contrato de asyncapi coorespondeinte a los datos ingresados
        Autor: Angel Santander Desarrollador
        """
        # Extraer datos de la solicitud
        body = request.get_json()
        if not body:
            return make_response({
                "status": "error",
                "message": "Request body is required",
                "details": "El cuerpo de la solicitud no puede estar vacío"
            }), 400
        
        # Si el body tiene asyncApiData, extraerlo (formato de generate-adapter)
        # Si no, usar el body directamente (formato de async-apis)
        if "asyncApiData" in body:
            async_api_data = body.get("asyncApiData")
            if not async_api_data:
                return make_response({
                    "status": "error",
                    "message": "asyncApiData is required",
                    "details": "El campo 'asyncApiData' no puede estar vacío"
                }), 400
            body = async_api_data
        
        try:
            payload: AsyncApiRequest = AsyncApiRequest(**body)
        except ValidationError as e:
            errors = []
            for error in e.errors():
                field = " -> ".join(str(loc) for loc in error["loc"])
                errors.append(f"{field}: {error['msg']}")
            return make_response({
                "status": "error",
                "message": "Validation error",
                "details": errors
            }), 400
        
        response = AsyncApiService.generar(payload)

        # Configurar el prefijo del nombre del archivo basado en el tipo de AsyncApi
        prefix = "rcv" if payload.tipoAsyncApi.value == "consumer" else "snd"
        # Configurar el nombre del archivo para la descarga
        filename = f"ev-{prefix}-{payload.unidad.lower()}-{payload.dominio.lower()}-V{payload.version}.yaml".replace(" ", "-").lower()

        local_file_path = f"/tmp/{filename}"

        with open(local_file_path, 'w',encoding="utf-8") as file:
            file.write(response.getvalue().decode('utf-8'))

        s3_path = s3_client.upload_to_s3(local_file_path, filename)

        if s3_path:
            url = s3_client.get_presigned_url(filename)

        # Elimino el archivo local
        if os.path.exists(local_file_path):
            os.remove(local_file_path)

        return make_response({
            "status": "success",
            "link_download": url,
        }), 200
