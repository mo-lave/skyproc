/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc.assetsProcessing;

import org.testng.Assert;
import org.testng.annotations.Test;
import skyproc.FakeSPImporter;
import skyproc.GRUP_TYPE;
import skyproc.Mod;
import skyproc.SubStringPointer;

/**
 *
 * @author mo-lave
 */
public class LooseFilesStringLocationsImporterNGTest {
    
    protected final GRUP_TYPE testGroupType = GRUP_TYPE.GMST;
    protected final Boolean isPluginMaster = true;
    
    public LooseFilesStringLocationsImporterNGTest() {
    }

    @Test
    public void testCreateAssetsReader_ReadFromCustomDataath() throws Exception {
        final String mod = "ModWithLooseAssets";
        var stringLocationsImporter = new skyproc.assetsHelpers.LooseFilesStringLocationsImporter(SubStringPointer.Files.STRINGS, String.format("\\Strings\\%s_ENGLISH.strings", mod));
        Assert.assertNotNull(stringLocationsImporter.createAssetsReader(new Mod(String.format("%s.esp", mod), isPluginMaster), FakeSPImporter.create()));
    }
}
