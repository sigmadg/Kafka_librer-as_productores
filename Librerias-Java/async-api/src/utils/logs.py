import logging
import sys


def get_logger(level=logging.DEBUG):
    logger = logging.getLogger('TASK-SERIALIZACION')
    logger.setLevel(level)
    console_handler = logging.StreamHandler(sys.stdout)
    console_handler.setLevel(level)
    console_handler.setFormatter(verbose_formatter())
    logger.handlers.append(console_handler)
    return logger


def verbose_formatter():
    return logging.Formatter(
        '{'
        '"level":  "%(level)s",'
        '"service": "%(service)s",'
        '"timeservice": "%(timeservice)s",'
        '"trace": "%(trace)s",'
        '"span": "%(span)s",'
        '"parent": "%(parent)s",'
        '"pid": "%(pid)s",'
        '"thread": "%(thread)d",'
        '"class": "%(class)s",'
        '"message": "%(message)s"'
        '}'
    )
