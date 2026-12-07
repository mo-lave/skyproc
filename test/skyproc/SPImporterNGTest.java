/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

import java.io.IOException;
import org.testng.Assert;
import org.testng.annotations.Test;
import skyproc.exceptions.*;

/**
 *
 * @author mo-lave
 */
public class SPImporterNGTest {
    
    public SPImporterNGTest() {
    }
    
    protected final GRUP_TYPE baseGroupType = GRUP_TYPE.ALCH;

    @Test
    public void testLocateExistingMod_ModOrganizer() {
        Assert.assertTrue(createSPImporter().addMod("TestMod.esp").isFile());
    }
    
    protected SPImporter createSPImporter() {
        final String modOrganizerProfilePath = "Validation Files/ModOrganizerTestInstance/profiles/Test";
        
        SPGlobal.testing = true;
        SPGlobal.checkMissingMasters = true;
        SPGlobal.setGlobalPatch(new Mod("TestPatch.esp", false));
        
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
        importMasterAndPluginUnderTest("Skyrim.esm", "Update.esm", true);
    }

    @Test
    public void testImportActiveMods_ModOrganizer_LocatesMOManagedPlugins() throws IOException, MissingMaster {                
        Assert.assertNotEquals(SPImporter.importActiveMods(createSPImporter(), baseGroupType).size(), 0);
    }
    
    protected SPImporter importMasterAndPluginUnderTest(String masterPluginName, String pluginUnderTest, Boolean isPluginUnderTestMaster) throws BadMod, MissingMaster {
        final Boolean isPluginMaster = true;
        
        var importer = createSPImporter();
                
        importer.importMod(new ModListing(masterPluginName, isPluginMaster), 0, importer.getModManagerProfilePath(), true, baseGroupType);
        importer.importMod(new ModListing(pluginUnderTest, isPluginUnderTestMaster), 1, importer.getModManagerProfilePath(), true, baseGroupType);
        
        return importer;
    }

    @Test
    public void testImportMod_HandleIncorrectMasterNamingInPlugin() throws BadMod, MissingMaster {
        importMasterAndPluginUnderTest("HearthFires.esm", "IncorrectMasterCasing.esm", false);
    }
}
