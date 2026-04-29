import requests
from requests.exceptions import ConnectionError, Timeout, RequestException

# Función para enviar payload al microservicio en localhost
def send_payload(payload, url):
    headers = {'Content-Type': 'application/json'}
    try:
        response = requests.post(url, json=payload, headers=headers, timeout=5)
        if response.status_code == 201:
            print(f"Payload successfully sent to {url}")
        else:
            print(f"⚠️  Failed to send payload to {url}, status code: {response.status_code}")
            print(response.text)
    except ConnectionError as e:
        print(f"⚠️  No se pudo conectar al servicio de schema registry en {url}")
        print(f"   Esto es normal si el servicio no está corriendo. Continuando sin enviar el payload...")
        print(f"   Error: {str(e)}")
    except Timeout as e:
        print(f"⚠️  Timeout al conectar al servicio de schema registry en {url}")
        print(f"   Continuando sin enviar el payload...")
    except RequestException as e:
        print(f"⚠️  Error al enviar payload a {url}: {str(e)}")
        print(f"   Continuando sin enviar el payload...")
