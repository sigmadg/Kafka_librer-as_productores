def get_nested_value(dictionary, path, default=None):
    """
    Retrieve a value from a nested dictionary using a dot-separated path.

    Args:
        dictionary (dict): The dictionary to search.
        path (str): Dot-separated path (e.g., "parent.child.attribute").
        default: Default value if the path doesn't exist (default: None).

    Returns:
        The value at the specified path or the default if the path is invalid.
    """
    keys = path.split('.')
    current = dictionary

    for key in keys:
        if isinstance(current, dict) and key in current:
            current = current[key]
        else:
            return default  # Key doesn't exist or current isn't a dict

    return current
