from flask import Flask, request
from werkzeug.middleware.dispatcher import DispatcherMiddleware
from werkzeug.wrappers import Response
from .exceptions import exceptions_blueprint
from .startup import app as startup_app

basepath = startup_app.env.get_property("web.basepath")

app = Flask(__name__)

#
# def scope_per_request(name, bean_class):
#     with app.app_context():
#         def wrapper(func):
#             payload = request.get_json()
#             hash = generate_hash(payload)
#             key = name + hash
#             if not key in mock_cache:
#                 instance = func(startup_app.get_environment(), payload)
#                 mock_cache[key] = instance
#             else:
#                 instance = mock_cache[key]
#             return instance
#     return wrapper


app.wsgi_app = DispatcherMiddleware(
    Response('Base Path no encontrado', status=404),
    {basepath: app.wsgi_app}
)
from .controllers import health_blueprint, async_api_blueprint, producer_blueprint, adapter_blueprint

app.register_blueprint(health_blueprint)
app.register_blueprint(producer_blueprint)
app.register_blueprint(async_api_blueprint)
app.register_blueprint(exceptions_blueprint)
app.register_blueprint(adapter_blueprint)


@app.after_request
def add_header(response):
    response.headers["Access-Control-Allow-Origin"] = "*"
    response.headers["Access-Control-Allow-Headers"] = "*"
    response.headers["Access-Control-Allow-Methods"] = "*"

    response.headers['X-Frame-Options'] = '*'
    response.headers['Content-Security-Policy'] = "default-src 'self'; object-src 'none'; script-src 'self'; object-src 'self'; img-src 'self'; media-src 'self'; frame-src 'self'; font-src 'self'; connect-src 'self'; form-action 'none'; form-action 'self'; frame-ancestors 'none'"
    return response


@app.errorhandler(404)
def pagina_no_encontrada(error):
    return "Página no encontrada", 404
