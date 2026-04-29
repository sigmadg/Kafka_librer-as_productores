import os
import boto3
from botocore.config import Config
from botocore.exceptions import ClientError, NoCredentialsError, EndpointConnectionError


class S3Client:
    s3 = None

    def __init__(self, bucket, expiration,base_path, **kwargs):
        # Configurar timeouts para evitar que se quede bloqueado
        config = Config(
            connect_timeout=5,  # 5 segundos para conectar
            read_timeout=10,    # 10 segundos para leer
            retries={'max_attempts': 1}  # Solo 1 intento, no reintentar
        )
        
        # Agregar config a kwargs si no está presente
        if 'config' not in kwargs:
            kwargs['config'] = config
        
        self.s3 = boto3.client('s3', region_name='us-east-1', **kwargs)
        self.bucket = bucket
        self.expiration=expiration
        self.base_path = base_path

    def upload_to_s3(self,path_local,  path_s3):
        try:
            if not os.path.exists(path_local):
                print(f"Archivo no encontrado: {path_local}")
                return False
            
            print(f"📤 Intentando subir a S3: {path_s3}...")
            self.s3.upload_file(path_local, self.bucket, f"{self.base_path}/{path_s3}")
            print(f"✅ Archivo subido exitosamente a S3")
            return True
        except NoCredentialsError:
            print(f"⚠️  No hay credenciales de AWS configuradas. Saltando subida a S3.")
            return False
        except EndpointConnectionError as e:
            print(f"⚠️  No se pudo conectar a S3: {str(e)}. Saltando subida a S3.")
            return False
        except ClientError as e:
            print(f"⚠️  Error de cliente S3: {str(e)}. Saltando subida a S3.")
            return False
        except Exception as e:
            print(f"⚠️  Error inesperado al subir a S3: {str(e)}. Saltando subida a S3.")
            return False

    def get_presigned_url(self, object_key):
        url = self.s3.generate_presigned_url(
            'get_object',
            Params={'Bucket': self.bucket, 'Key': f"{self.base_path}/{object_key}"},
            ExpiresIn=self.expiration
        )

        return url


if __name__ == "__main__":
    result = S3Client("test-sergio-1028945").upload_to_s3(
        path='E:/Desarrollos/DataStreaming/flujo_ci_cd/adaptadores/installer-transformacion-prestamos-portafolio.zip',
        s3_key='adaptadores/installer-transformacion-prestamos-portafolio2.zip'
        )

    print(f"Resultado: {result}")

