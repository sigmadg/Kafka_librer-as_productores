import os
import boto3


class S3Client:
    s3 = None

    def __init__(self, bucket, expiration,base_path, **kwargs):

        self.s3 = boto3.client('s3', region_name='us-east-1', **kwargs)
        self.bucket = bucket
        self.expiration=expiration
        self.base_path = base_path

    def upload_to_s3(self,path_local,  path_s3):
        try:
            if not os.path.exists(path_local):
                print(f"Archivo no encontrado: {path_local}")
                return False
            self.s3.upload_file(path_local, self.bucket, f"{self.base_path}/{path_s3}")
            return True
        except Exception as e:
            print(f"Error inesperado: {str(e)}", exc_info=True)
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

