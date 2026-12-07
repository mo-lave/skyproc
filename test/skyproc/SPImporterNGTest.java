/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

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
    public void testGameESMs_Recognized() throws BadMod, MissingMaster {
        final String pluginName = "Update.esm";
        
        var importer = createSPImporter();

        SPGlobal.testing = true;
        SPGlobal.checkMissingMasters = true;
        SPGlobal.setGlobalPatch(new Mod("TestPatch.esp", false));
        
        importer.importMod(new ModListing("Skyrim.esm", true), 0, importer.getModManagerProfilePath(), true, GRUP_TYPE.ALCH);
        importer.importMod(new ModListing(pluginName, true), 0, importer.getModManagerProfilePath(), true, GRUP_TYPE.ALCH);
    }
}
