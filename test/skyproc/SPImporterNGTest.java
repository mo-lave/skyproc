/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.Arrays;
import org.testng.Assert;
import org.testng.annotations.*;
import static skyproc.SkyProcTester.skip;
import skyproc.exceptions.*;

/**
 *
 * @author mo-lave
 */
public class SPImporterNGTest {
    
    protected final GRUP_TYPE testGroupType = GRUP_TYPE.GMST;
    protected final Boolean isPluginMaster = true;
    
    @BeforeSuite
    public void setupSuite() {
    }

    
    @AfterSuite
    public void teardownSuite() {
        SPGlobal.closeDebug();
    }
    
    @BeforeTest
    public void setupTest() {
        SkyProcTester.setSkyProcGlobal();
    }

    
    @AfterTest
    public void teardownTest() {
        SPGlobal.reset();
    }

    @Test
    public void testLocateExistingMod_ModOrganizer() {
        Assert.assertTrue(createSPImporter().addMod("TestMod.esp").isFile());
    }
    
    protected SPImporter createSPImporter() {
        return FakeSPImporter.create();
    }

    @Test
    public void testLocateExistingMod_ModOrganizer_MultipleActiveMods() {
        final String pluginName = "TestMod2.esp";
        
        var file = createSPImporter().addMod(pluginName);
        Assert.assertTrue(file.isFile());
        Assert.assertEquals(file.getName(), pluginName);
    }

    @Test
    public void testGameProvidedESMMasters_Recognized() throws BadMod, MissingMaster {
        importMasterAndPluginUnderTest("Update.esm", isPluginMaster, "Skyrim.esm");
    }

    @Test
    public void testImportActiveMods_ModOrganizer_LocatesMOManagedPlugins() throws IOException, MissingMaster {                
        Assert.assertNotEquals(SPImporter.importActiveMods(createSPImporter(), testGroupType).size(), 0);
    }
    
    protected SPImporter importMasterAndPluginUnderTest(String pluginUnderTest, Boolean isPluginUnderTestMaster, String... masterPluginNames) throws BadMod, MissingMaster {
        var importer = createSPImporter();
        
        for (var masterPluginName : masterPluginNames) {
            importer.importMod(new ModListing(masterPluginName, isPluginMaster), 0, importer.getModManagerProfilePath(), true, testGroupType);
        }
        importer.importMod(new ModListing(pluginUnderTest, isPluginUnderTestMaster), 1, importer.getModManagerProfilePath(), true, testGroupType);
        
        return importer;
    }

    @Test
    public void testImportMod_HandleIncorrectMasterNamingInPlugin() throws BadMod, MissingMaster {
        importMasterAndPluginUnderTest("IncorrectMasterCasing.esp", !isPluginMaster, "HearthFires.esm");
    }

    @Test
    public void testImportMod_FindCreationClub() throws BadMod, MissingMaster {
        importMasterAndPluginUnderTest("ccBGSSSE000-Dummy.esm", !isPluginMaster, "Skyrim.esm", "Update.esm", "Dawnguard.esm", "HearthFires.esm", "Dragonborn.esm");
    }

    @Test
    public void testImportMod_SuccessfulConsecutiveRun_AfterPatch() throws Exception {
        var modPackage = new SkyProcTester.ModTestPackage("Skyrim.esm", "Skyrim.esm", "Update.esm");
	getValidPackage(modPackage, testGroupType, GRUP_TYPE.KYWD);
    }
    
    protected SkyProcTester.ModTestPackage getValidPackage(SkyProcTester.ModTestPackage p, GRUP_TYPE... types) throws Exception {
        var importer = createSPImporter();
	for (GRUP_TYPE g : types) {
	    if (!GRUP_TYPE.unfinished(g) && !GRUP_TYPE.internal(g) && !skip.contains(g)) {
                for(ModListing m : p.importList)
                {
                    SPImporter.importMod(importer, m, SPGlobal.getDataPath(), g);
                }
                createPatchedMod(g, p);
	    }
	}

	SPGlobal.reset();
	return p;
    }

    protected Mod createPatchedMod(GRUP_TYPE type, SkyProcTester.ModTestPackage p) throws IOException, BadRecord, BadMod {
	Mod patch = new Mod(new ModListing("Test.esp"));
	patch.addAsOverrides(SPDatabase.getMod(p.main), type);
        var importer = createSPImporter();
        patch.export(importer, Paths.get("Validation Files", "ModOrganizerTestInstance", "mods", "TestPatchGenerated", patch.getName()));
        return patch;
    }
    
    @Test
    public void testGetActiveModList_ImportCreationClub() throws Exception {
        var importer = createSPImporter();
        var installationFolder = Paths.get("Validation Files", "TestGameInstallation").toString();
        var actualModList = SPImporter.getActiveModList(installationFolder, importer)
            .stream()
            .map(m -> m.print())
            .toList();
        var expectedModList = Arrays.asList(
          "Skyrim.esm",
          "Update.esm",
          "Dawnguard.esm",
          "HearthFires.esm",
          "Dragonborn.esm",
          "ccbgssse000-dummy.esm",
          "ccbgssse001-dummy.esm",
          "TestMod.esp"
        );

        for (var i = 0; i < expectedModList.size(); ++i) {
            final String expectedMod = expectedModList.get(i);
            final String actualMod = actualModList.get(i);
            Assert.assertTrue(expectedMod.equalsIgnoreCase(actualMod), String.format("Expected plugin: %s. Actual plugin: %s.", expectedMod, actualMod));
            if (expectedMod.equals("TestMod.esp")) {
                break;
            }
        }
    }

    @Test
    public void testImportMod_FindsStringsFiles() throws Exception {
        assertStringsPrecence("ccbgssse000-dummy.esm", true);
        assertStringsPrecence("ccbgssse001-dummy.esm", false);
    }

    protected void assertStringsPrecence(String pluginName, Boolean isStringsFileExpectedPresent) throws MissingMaster, BadMod {
        var importer = importMasterAndPluginUnderTest(pluginName, !isPluginMaster, "Skyrim.esm", "Update.esm", "Dawnguard.esm", "HearthFires.esm", "Dragonborn.esm");
        Assert.assertEquals(importer.containsWarning(pluginName, "did not have Strings files"), !isStringsFileExpectedPresent);
    }

    @Test
    public void testImportMod_ImportsGamePlugin_NoModManagerProfileSpecified() throws Exception {
        Assert.assertNull(importModToNonModManagedGame("Skyrim.esm"));
    }

    protected Exception importModToNonModManagedGame(String pluginName) throws BadMod, MissingMaster {
        final String gameInstallationPath = Paths.get("Validation Files", "TestGameInstallation").toString();
        final String modOrganizerProfilePath = null;
        
        var importer = FakeSPImporter.createDefaultImporter(gameInstallationPath, modOrganizerProfilePath);
        
        try {
            importer.importMod(new ModListing(pluginName, isPluginMaster), 0, importer.getModManagerProfilePath(), true, testGroupType);
        }
        catch (BadMod e) {
            return e;
        }
        return null;
    }

    @Test
    public void testImportStringLocations_LooseStringLocationsFound() throws Exception {
        var importer = createSPImporter();
        var modListing = new ModListing("ModWithLooseAssets.esp", !isPluginMaster);
        var mod = new Mod(modListing, !isPluginMaster);
        importer.importStringLocations(mod);
        Assert.assertTrue(importer.hasWarnings());
    }
    
    @Test
    public void testImportMod_ThrowsErrorMessage_PluginFileNotFound() throws Exception {
        // Why: Skyntinel soon, trust.
        final String missingPlugin = "Sentinel.esm";
        
        var exceptionResult = importModToNonModManagedGame(missingPlugin);
        Assert.assertEquals(String.format("Mod not found while attempting to import: %s", missingPlugin), exceptionResult.getMessage());
    }

    @Test
    public void testGetPatchFormVersion_SkyrimSEAE() throws Exception {
        var importer = importMasterAndPluginUnderTest("TestMod.esp", !isPluginMaster, "Skyrim.esm", "Update.esm", "Dawnguard.esm", "HearthFires.esm", "Dragonborn.esm");
	Mod patch = new Mod(new ModListing("Test.esp"));
        patch.export(importer, Paths.get("Validation Files", "ModOrganizerTestInstance", "mods", "TestPatchGenerated", patch.getName()));
        var header = patch.getFormVersion();
        
        final int skyrimAESEFormVersion = 44;
        
        Assert.assertEquals(header, skyrimAESEFormVersion);
    }
}
