from .template_loader import *
import os

def get_jdk_environment(jdk):
    jdk_map = {
        "21-3": "JAVA_21",
        "17-2":  "JAVA_17",
        "17-3": "JAVA_17"
    }
    jdk_var = jdk_map.get(jdk)
    variables = os.environ.copy()
    variables["PATH"] = variables["PATH"].replace(variables["JAVA_HOME"], variables[jdk_var])
    variables["JAVA_HOME"] = variables[jdk_var]
    return variables
