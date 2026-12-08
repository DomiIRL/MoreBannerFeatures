# Prints the build and upload jobs of a publish run as GitHub step outputs: every node:platform pair whose jar is not
# on that site yet, so publishing the same mod.version again only uploads the nodes added since.
# Usage: publish_jobs.py <mod.version> [node:platform ...]   (pairs given: exactly those, nothing skipped)
import json, subprocess, sys, urllib.request

MODRINTH_PROJECT = "FOaR4sIZ"
CURSEFORGE_PROJECT = 515000
PLATFORMS = ("Modrinth", "Curseforge")


def get(url):
    req = urllib.request.Request(url, headers={"User-Agent": "MoreBannerFeatures-publish"})
    with urllib.request.urlopen(req, timeout=30) as r:
        return json.load(r)


def modrinth_versions():
    return {v["version_number"] for v in get(f"https://api.modrinth.com/v2/project/{MODRINTH_PROJECT}/version?include_changelog=false")}


def curseforge_files():
    # The core API needs a key the project does not have; this is the list the CurseForge site itself pages through
    names, page = set(), 0
    while True:
        d = get(f"https://www.curseforge.com/api/v1/mods/{CURSEFORGE_PROJECT}/files?pageIndex={page}&pageSize=50")
        names |= {f["fileName"] for f in d["data"]}
        page += 1
        if page * 50 >= d["pagination"]["totalCount"]:
            return names


def missing(nodes, version, on_modrinth, on_curseforge):
    pairs = []
    for node in nodes:
        if f"{version}+{node}" not in on_modrinth:
            pairs.append((node, "Modrinth"))
        # CurseForge stores the jar name with "+" turned into "-"
        if f"MoreBannerFeatures-{version}-{node}.jar" not in on_curseforge:
            pairs.append((node, "Curseforge"))
    return pairs


def outputs(pairs):
    return ["nodes=" + json.dumps(sorted({n for n, _ in pairs})),
            "jobs=" + json.dumps([{"node": n, "platform": p} for n, p in pairs])]


if __name__ == "__main__":
    version, only = sys.argv[1], sys.argv[2:]
    if only:
        pairs = [tuple(p.split(":")) for p in only]
    else:
        nodes = json.loads(subprocess.check_output([sys.executable, ".github/nodes.py"]))
        pairs = missing(nodes, version, modrinth_versions(), curseforge_files())
        done = len(nodes) * len(PLATFORMS) - len(pairs)
        print(f"{done} uploads of {version} already on the sites, {len(pairs)} to go: {pairs}", file=sys.stderr)
    for line in outputs(pairs):
        print(line)
