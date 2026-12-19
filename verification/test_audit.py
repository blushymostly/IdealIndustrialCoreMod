import unittest
from audit import scan_postea, classify

class MigrationTest(unittest.TestCase):
    def test_compare_output_and_chance_together(self):
        row = 'GT gt.recipe.centrifuge|gendustry:HoneyComb@1x1:null,|a:null,b:null,|||128|5|0|null|[100, 200]|null|null'
        swapped = row.replace('a:null,b:null', 'b:null,a:null')
        self.assertNotEqual(classify(row), classify(swapped))
        self.assertEqual(classify(row), classify(swapped.replace('100, 200', '200, 100')))

    def test_existing_id(self):
        src='ItemStackReplacementManager.addSimpleReplacement("IC2:cell", 6, stack);'
        rule=dict(kind="ItemStack", id="IC2:cell", meta=6)
        self.assertTrue(scan_postea(src,[rule])[1])
        self.assertFalse(scan_postea(src,[dict(rule, meta=7)])[1])
        self.assertTrue(scan_postea(src,[dict(rule, meta="*")])[1])
        self.assertTrue(scan_postea("",[rule,rule])[1])

    def test_unqualified_mapping(self):
        src='BlockReplacementManager.addSimpleReplacement("IC2:glass", block, 2);'
        self.assertTrue(scan_postea(src,[dict(kind="Block",id="IC2:glass",meta=0)])[1])
