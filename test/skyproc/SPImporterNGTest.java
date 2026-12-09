/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import lev.Ln;
import org.testng.Assert;
import org.testng.annotations.*;
import static skyproc.SkyProcTester.badIDs;
import static skyproc.SkyProcTester.skip;
import static skyproc.SkyProcTester.types;
import skyproc.exceptions.*;

/**
 *
 * @author mo-lave
 */
public class SPImporterNGTest {
    
    public SPImporterNGTest() {
    }
    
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
        final String modOrganizerProfilePath = "Validation Files/ModOrganizerTestInstance/profiles/Test";
        
        return new SPImporter(modOrganizerProfilePath);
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
        final Boolean isPluginMaster = true;
        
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
    public void testgetActiveModList_IncludeCreationClub() throws BadMod, MissingMaster {
        importMasterAndPluginUnderTest("ccBGSSE00-Dummy.esm", !isPluginMaster, "Skyrim.esm", "Update.esm", "Dawnguard.esm", "HearthFires.esm", "Dragonborn.esm");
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

    private static Mod createPatchedMod(GRUP_TYPE type, SkyProcTester.ModTestPackage p) throws IOException, BadRecord, BadMod {
	Mod patch = new Mod(new ModListing("Test.esp"));
	patch.addAsOverrides(SPDatabase.getMod(p.main), type);
        patch.export(Paths.get("Validation Files", "ModOrganizerTestInstance", "TestPatchGenerated", patch.getName()).toFile());
        return patch;
    }
}
