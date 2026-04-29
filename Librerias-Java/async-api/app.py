from src import app
import os

if __name__ == '__main__':
    PORT = os.environ.get("PORT", 9090)
    app.config['JSON_AS_ASCII'] = False
    app.run(host="0.0.0.0", port=PORT, debug=True, use_reloader=True)

