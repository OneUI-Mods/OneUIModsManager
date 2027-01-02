#!/usr/bin/env python3
"""秘密情報を読み込まずに公開アプリカタログを検証する。"""
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parent.parent


def main():
    source = (ROOT / 'catalog/apps.json').read_bytes()
    catalog = json.loads(source)
    if catalog['schema'] != 1 or not 1 <= len(catalog['apps']) <= 100:
        raise ValueError('Unsupported catalog schema or size')
    repos, packages = set(), set()
    for app in catalog['apps']:
        repo, package = app['repo'], app['packageName']
        if not re.fullmatch(r'[A-Za-z0-9_.-]+', repo) or repo in repos:
            raise ValueError('Invalid or duplicate repository')
        if not re.fullmatch(r'[a-zA-Z][a-zA-Z0-9_]*(?:\.[a-zA-Z0-9_]+)+', package) or package in packages:
            raise ValueError('Invalid or duplicate package')
        repos.add(repo)
        packages.add(package)
        if not app['certificates'] or any(not re.fullmatch(r'[a-f0-9]{64}', cert) for cert in app['certificates']):
            raise ValueError('Invalid certificate fingerprint')
        if 'descriptions' in app:
            descriptions = app['descriptions']
            if not isinstance(descriptions, dict) or not descriptions or any(
                not isinstance(tag, str) or not tag.strip()
                or not isinstance(text, str) or not text.strip() or len(text) > 400
                for tag, text in descriptions.items()
            ):
                raise ValueError(f'Invalid descriptions for {repo}')
        if 'knownVersions' in app:
            raise ValueError('Release versions belong to GitHub releases, not the app catalog')
    print(f'Catalog verified: {len(repos)} applications')


if __name__ == '__main__':
    main()
