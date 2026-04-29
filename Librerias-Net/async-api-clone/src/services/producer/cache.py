from datetime import datetime, timedelta, time
from threading import Thread, RLock
import time


class Cache:
    data: dict = {}
    times:dict = {}
    expiration_thread: Thread = None
    duration: timedelta
    lock = None

    def __init__(self, duration: timedelta ):
        self.data = {}
        self.times = {}
        self.duration = duration
        self.lock = RLock()
        def check(data: dict, times: dict):
            while True:
                current = datetime.now()
                with self.lock:
                    delete_keys = []
                    for key, creation_timestamp in times.items():
                        if (current - creation_timestamp) > self.duration:
                            print(f"Expirando {key}")
                            delete_keys.append(key)
                    for key in delete_keys:
                        del data[key]
                        del times[key]
                time.sleep(1)

        self.expiration_thread = Thread(target=check, args=(self.data, self.times,))
        self.expiration_thread.start()


    def put(self, key, value):
        self.data[key] = value
        self.times[key] = datetime.now()

    def _get(self, key, callback, current):
        creation_timestamp = self.times.get(key)
        if creation_timestamp is None:
            if callback is not None:
                new_value = callback(key)
                self.put(key, new_value)
                return new_value
            else:
                raise Exception("There is not key")

        if (current - creation_timestamp) > self.duration:
            print(f"Erpirando {key}")
            del self.data[key]
            del self.times[key]
            if callback is not None:
                new_value = callback(key)
                self.put(key, new_value)
                return new_value

        return self.data.get(key)

    def get(self, key, callback=None):
        current = datetime.now()
        result = None
        with self.lock:
            result = self._get(key, callback, current)

        if result is None:
            raise Exception("Error")
        return result

