FROM python:3.10-bookworm

# Evitar problemas con la salida de Python en contenedores Docker
ENV PYTHONUNBUFFERED=1

# Establecer el directorio de trabajo
WORKDIR /opt

# Instalar gunicorn
RUN pip install gunicorn

ARG INSTALLER_PATH

ADD $INSTALLER_PATH/installer.tar.gz /opt

ADD installers/libs/lib.tar.gz /home/root/.m2/repository

RUN dpkg -i /opt/jdk-21_linux-x64_bin.deb
RUN dpkg -i /opt/jdk-17.0.12_linux-x64_bin.deb
RUN chmod +x  /opt/apache-maven-3.9.9/bin/mvn

# Copiar el código fuente y los archivos necesarios
COPY ./src /opt/task-async-api
COPY ./libs/library_config_vault-0.0.0-py3-none-any.whl /opt/libs/library_config_vault-0.0.0-py3-none-any.whl
RUN pip install ./libs/library_config_vault-0.0.0-py3-none-any.whl
COPY ./requirements.txt /opt/requirements.txt
COPY ./docker/run.sh /opt/run.sh
COPY ./avro-tools-1.12.0.jar /opt/avro-tools-1.12.0.jar


# Instalar las dependencias de Python
RUN pip3 install --no-cache-dir --only-binary :all: -r requirements.txt

# Establecer variables de entorno y exponer el puerto

ENV JAVA_17=/usr/lib/jvm/jdk-17.0.12-oracle-x64
ENV JAVA_21=/usr/lib/jvm/jdk-21.0.5-oracle-x64
ENV JAVA_HOME="$JAVA_21"
ENV PATH="/opt/apache-maven-3.9.9/bin:$JAVA_HOME/bin:$PATH"
ENV PORT=8080
ENV VAULT_PROFILE=coe
EXPOSE $PORT

# Comando para ejecutar la aplicación
CMD ["sh", "./run.sh"]