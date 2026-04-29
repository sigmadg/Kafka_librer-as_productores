import argparse
from commands import generate_project_structure, create_simple_producer_project
from commands.consumer import create_simple_consumer_project

def main():
    parser = argparse.ArgumentParser(description="Example Project Generation tool")

    commands = parser.add_subparsers(dest="subcommand")

    producer_parser = commands.add_parser('producer', help='Generate template file')
    # Add arguments
    producer_parser.add_argument("-u", "--unit", type=str, required=True, help="Bussiness Unit")
    producer_parser.add_argument("-d", "--domain", type=str, required=True, help="Domain")
    producer_parser.add_argument("-t", "--topics", nargs='+', type=str, required=True,
                                 help="List of topics")
    producer_parser.add_argument("--jdk", type=str, help="jdk version", default="21")
    producer_parser.add_argument("--lang", type=str, help="lang", default="es")
    producer_parser.add_argument("--spring", type=str, help="lang", default=2)
    producer_parser.add_argument("--suffix", type=str, help="suffix in case of multiple versions")
    producer_parser.add_argument("-a:v","--adapter_version", type=str, help="Library adapter version", default="0.0.1")

    consumer_parser = commands.add_parser('consumer', help='add bean config')
    # Add arguments
    consumer_parser.add_argument("-u", "--unit", type=str, required=True, help="Unidad de negocio")
    consumer_parser.add_argument("-d", "--domain", type=str, required=True, help="dominio")
    consumer_parser.add_argument("-t", "--topics", nargs='+', type=str, required=True,
                                 help="List of topics")
    consumer_parser.add_argument("--jdk", type=str, help="jdk version", default="21")
    consumer_parser.add_argument("--lang", type=str, help="lang", default="es")
    consumer_parser.add_argument("--spring", type=str, help="lang", default=3)
    consumer_parser.add_argument("--suffix", type=str, help="suffix in case of multiple versions")
    consumer_parser.add_argument("-a:v","--adapter_version", type=str, help="Library adapter version", default="0.0.1")

    consumer_parser = commands.add_parser('both', help='generate example for both producer and consumer')
    # Add arguments
    consumer_parser.add_argument("-u", "--unit", type=str, required=True, help="Bussiness Unit")
    consumer_parser.add_argument("-d", "--domain", type=str, required=True, help="Damain")
    consumer_parser.add_argument("-t", "--topics", nargs='+', type=str, required=True,
                                help="List of topics")
    consumer_parser.add_argument("--jdk", type=str, help="jdk version", default="21")
    consumer_parser.add_argument("--lang", type=str, help="lang", default="es")
    consumer_parser.add_argument("--spring", type=str, help="lang", default=3)
    consumer_parser.add_argument("--suffix", type=str, help="suffix in case of multiple versions")
    consumer_parser.add_argument("-a:v","--adapter_version", type=str, help="Library adapter version", default="0.0.1")

    # Parse arguments
    args = parser.parse_args()

    version_key = f"{args.jdk}-{args.spring}"

    if args.subcommand == 'producer':
        print("producer")
    elif args.subcommand == 'consumer':
        print("consumer")

    elif args.subcommand == 'both':
        project_path = generate_project_structure(unidad_negocio=args.unit, dominio=args.domain, suffix=args.suffix, version_key=version_key, template="producer")
        create_simple_producer_project(unidad_negocio=args.unit, dominio=args.domain, project_path=project_path, topics=args.topics, version_key=version_key, adapter_version=args.adapter_version,
                                       suffix=args.suffix)
        project_path = generate_project_structure(unidad_negocio=args.unit, dominio=args.domain, suffix=args.suffix, version_key=version_key, template="consumer")
        create_simple_consumer_project(unidad_negocio=args.unit, dominio=args.domain, project_path=project_path, topics=args.topics, version_key=version_key, adapter_version=args.adapter_version,
                                       suffix=args.suffix)


if __name__ == "__main__":

    main()

