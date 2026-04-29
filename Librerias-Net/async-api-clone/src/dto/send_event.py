from pydantic import BaseModel, Field, AliasChoices
from typing import Any

class Transaction(BaseModel):
    id: str
    dateTime: str = Field(validation_alias=AliasChoices('dateTime', 'fechaHora'), serialization_alias='fechaHora')
    name: str = Field(validation_alias=AliasChoices('name', 'nombre'), serialization_alias="nombre")
    action: str = Field(validation_alias=AliasChoices('action', 'accion'), serialization_alias="accion")
    processStartDate: str = Field(validation_alias=AliasChoices('processStartDate', 'fechaInicioProceso'), serialization_alias="fechaInicioProceso")
    processEndDate: str = Field(validation_alias=AliasChoices('processEndDate', 'fechaFinProceso'), serialization_alias="fechaFinProceso")

class SendEventRequest(BaseModel):
    transaction: Transaction = Field(validation_alias=AliasChoices('transaction', 'transaccion'), serialization_alias="transaccion")
    operation: Any = Field(validation_alias=AliasChoices('operation', 'operacion'), serialization_alias="operacion")



