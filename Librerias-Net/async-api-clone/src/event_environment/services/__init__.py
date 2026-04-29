import boto3
import json
import base64
from library_config_vault import Application
import os
import tempfile



class SecretsUtil:

    def __init__(self, app: Application):
        self.app: Application = app
        self.client = self.app.get_container().secret_manager_client()

    def get_pem_and_keypass_from_secrets_manager(self,  secret_name):
        # Crear cliente de Secrets Manager

        # Recuperar el secreto
        response = self.client.get_secret_value(SecretId=secret_name)
        secret_value = json.loads(response['SecretString'])  # Convertir a diccionario
        print(f'Valores recuperados de los secretos: {secret_value}')
        # Decodificar los valores en Base64
        pem_contents = {
            'ca': base64.b64decode(secret_value['var-lnc-transversal-caPem']).decode('utf-8'),
            'cert': base64.b64decode(secret_value['var-lnc-transversal-cerPem']).decode('utf-8'),
            'key': base64.b64decode(secret_value['var-lnc-transversal-keyPem']).decode('utf-8')
        }
        key_pass = secret_value.get('var-lnc-transversal-keyPass')
        return key_pass, pem_contents

    def save_pem_files(self, pem_contents):
        temp_dir = tempfile.gettempdir()
        rutas = {}

        for key, content in pem_contents.items():
            file_path = os.path.join(temp_dir, f"{key}.pem")
            with open(file_path, 'w') as pem_file:
                pem_file.write(content)
            rutas[key] = file_path
        return rutas

    def download_pem_from_secrets(self, secret_name):
        key_pass, pem_contents = self.get_pem_and_keypass_from_secrets_manager(secret_name)
        paths = self.save_pem_files(pem_contents)
        return {
            'security.protocol': 'SSL',
            'ssl.ca.location': paths['ca'],   # Ruta al archivo CA
            'ssl.certificate.location': paths['cert'],  # Ruta al archivo de certificado
            'ssl.key.location': paths['key'],  # Ruta al archivo de clave privada
            'ssl.key.password': key_pass  # Contraseña de la clave privada
        }

