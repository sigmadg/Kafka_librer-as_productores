# Definir los parámetros
P = 10000  # Inversión mensual en pesos
r_anual = 0.15  # 15% anual
r = (1 + r_anual) ** (1/12) - 1  # Calcular el rendimiento mensual equivalente
target_ganancias = 60000  # Meta de ganancias totales para poder retirar 60,000 pesos al mes

# Inicializar variables
FV = 0  # Valor futuro (saldo acumulado)
n = 0  # Meses

# Iterar para calcular el saldo acumulado mes a mes
while FV < target_ganancias:
    FV += P  # Agregar inversión mensual
    FV *= (1 + r)  # Aplicar el rendimiento mensual compuesto
    n += 1  # Contar los meses

print(n)  # Devolver el número de meses necesarios para alcanzar la meta.
