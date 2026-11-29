import unittest

from verify_runtime_inventory import verify_inventory


class RuntimeInventoryTest(unittest.TestCase):
    def setUp(self):
        self.purl = "pkg:maven/example/library@1.0?type=jar"
        self.pin = {
            "purl": self.purl, "sha256": "a" * 64, "spdx": "Apache-2.0",
            "artifact": "https://repo.maven.apache.org/maven2/example/library/1.0/library-1.0.jar",
            "license-pom": "https://repo.maven.apache.org/maven2/example/library/1.0/library-1.0.pom",
        }
        self.item = {"purl": self.purl, "hashes": [{"alg": "SHA-256", "content": "a" * 64}]}

    def test_exact_component_matches(self):
        self.assertEqual(verify_inventory([self.pin], {"components": [self.item]}), 1)

    def test_missing_or_duplicate_components_are_rejected(self):
        for components in ([], [self.item, self.item]):
            with self.subTest(components=components), self.assertRaises(ValueError):
                verify_inventory([self.pin], {"components": components})

    def test_missing_duplicate_or_tampered_pins_are_rejected(self):
        for pins in ([], [self.pin, self.pin], [dict(self.pin, sha256="b" * 64)]):
            with self.subTest(pins=pins), self.assertRaises(ValueError):
                verify_inventory(pins, {"components": [self.item]})
