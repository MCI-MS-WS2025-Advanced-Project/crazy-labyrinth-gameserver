[private]
default:
    just --list --unsorted

build:
    ./mvnw clean install

run:
    ./mvnw spring-boot:run

clean:
    ./mvnw clean

test:
    ./mvnw test

check:
    ./mvnw spotless:check

format:
    ./mvnw spotless:apply

# Run any Terraform command in terraform/ with CloudStack & S3 credentials loaded from cmk
tf *args:
    #!/usr/bin/env bash
    set -euo pipefail
    eval "$(python3 - <<'PY'
    import configparser, json, os, shlex, subprocess

    env = {}

    if not os.environ.get("CLOUDSTACK_API_KEY"):
        cp = configparser.ConfigParser()
        with open(os.path.expanduser("~/.cmk/config")) as f:
            cp.read_string("[_root]\n" + f.read())
        prof = cp["_root"]["profile"].strip()
        sec = cp[prof]
        env["CLOUDSTACK_API_URL"] = sec["url"].strip()
        env["CLOUDSTACK_API_KEY"] = sec["apikey"].strip()
        env["CLOUDSTACK_SECRET_KEY"] = sec["secretkey"].strip()

    if not os.environ.get("AWS_ACCESS_KEY_ID"):
        bucket_raw = subprocess.check_output(
            [
                "cmk", "list", "buckets",
                "projectid=c46684ab-4b6b-470c-97b2-0a2940340a4f",
                "name=team06-terraform-state",
            ],
            text=True,
        )
        bucket = json.loads(bucket_raw)["bucket"][0]
        env["AWS_ACCESS_KEY_ID"] = bucket["accesskey"]
        env["AWS_SECRET_ACCESS_KEY"] = bucket["usersecretkey"]

    for k, v in env.items():
        print(f"export {k}={shlex.quote(v)}")
    PY
    )"
    terraform -chdir=terraform {{args}}
