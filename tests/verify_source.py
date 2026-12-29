"""Static contract checks only. They do not compile or execute Android code."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET
root = Path(__file__).resolve().parents[1]
manifest = ET.parse(root/'app/src/main/AndroidManifest.xml').getroot()
ns = '{http://schemas.android.com/apk/res/android}'
java = (root/'app/src/main/java/br/com/nexora/securitycheck/MainActivity.java').read_text()
class StaticContract(unittest.TestCase):
    def test_only_normal_network_permission(self):
        self.assertEqual([p.attrib[ns+'name'] for p in manifest.findall('uses-permission')],
                         ['android.permission.ACCESS_NETWORK_STATE'])
    def test_no_services_receivers_providers(self):
        app = manifest.find('application')
        for tag in ('service','receiver','provider'):
            self.assertFalse(app.findall(tag))
    def test_no_backup_or_cleartext(self):
        app = manifest.find('application')
        self.assertEqual(app.attrib[ns+'allowBackup'], 'false')
        self.assertEqual(app.attrib[ns+'usesCleartextTraffic'], 'false')
    def test_release_not_debuggable(self):
        self.assertIn('debuggable false', (root/'app/build.gradle').read_text())
    def test_no_unsafe_operations_in_source(self):
        for term in ('Runtime.getRuntime()', 'ProcessBuilder', 'Settings.Global.put',
                     'Settings.Secure.put', 'MediaProjectionManager', 'TYPE_APPLICATION_OVERLAY',
                     'getDeviceId(', 'getSubscriberId(', 'HttpURLConnection', 'getScanResults('):
            self.assertNotIn(term, java)
    def test_no_false_developer_status(self):
        self.assertNotIn('Settings.Global.ADB_ENABLED', java)
        self.assertNotIn('Settings.Global.DEVELOPMENT_SETTINGS_ENABLED', java)
        self.assertIn('de forma confiável', java)
    def test_diagnostic_methods_present(self):
        for term in ('getActiveNetwork()', 'getNetworkCapabilities(net)', 'getLinkProperties(net)',
                     'isDeviceSecure()', 'getEnabledAccessibilityServiceList', 'copyReport()'):
            self.assertIn(term, java)
    def test_no_device_network_identifiers_in_report(self):
        for term in ('getSSID()', 'getBSSID()', 'getHostAddress()', 'getMacAddress()'):
            self.assertNotIn(term, java)
if __name__ == '__main__': unittest.main(verbosity=2)
