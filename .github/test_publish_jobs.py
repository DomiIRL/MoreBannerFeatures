import json, unittest

from publish_jobs import missing, outputs


class MissingTest(unittest.TestCase):
    def test_skips_what_each_site_has(self):
        pairs = missing(["26.3-fabric", "26.4-fabric"], "2.4.2",
                        {"2.4.2+26.3-fabric"},
                        {"MoreBannerFeatures-2.4.2-26.3-fabric.jar", "MoreBannerFeatures-2.4.2-26.4-fabric.jar"})
        self.assertEqual(pairs, [("26.4-fabric", "Modrinth")])

    def test_other_versions_do_not_count(self):
        pairs = missing(["26.3-fabric"], "2.4.3", {"2.4.2+26.3-fabric"}, {"MoreBannerFeatures-2.4.2-26.3-fabric.jar"})
        self.assertEqual(pairs, [("26.3-fabric", "Modrinth"), ("26.3-fabric", "Curseforge")])

    def test_nothing_missing(self):
        self.assertEqual(missing(["1.21.1-forge"], "2.4.2", {"2.4.2+1.21.1-forge"},
                                 {"MoreBannerFeatures-2.4.2-1.21.1-forge.jar"}), [])

    def test_outputs_build_each_node_once(self):
        nodes, jobs = outputs([("26.4-fabric", "Modrinth"), ("26.4-fabric", "Curseforge")])
        self.assertEqual(json.loads(nodes.removeprefix("nodes=")), ["26.4-fabric"])
        self.assertEqual(len(json.loads(jobs.removeprefix("jobs="))), 2)


if __name__ == "__main__":
    unittest.main()
