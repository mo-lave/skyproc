/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc.assetsHelpers;

import java.nio.file.Path;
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
    public void testCreateAssetsReader_ReadFromCustomDataPath() throws Exception {
        final String mod = "ccbgssse002-loosefiles";
        var pluginFolderPath = Path.of("Validation Files", "TestGameInstallation", "Data", "Strings", String.format("%s_ENGLISH.STRINGS", mod));
        var stringLocationsImporter = new skyproc.assetsHelpers.LooseFilesStringLocationsImporter(SubStringPointer.Files.STRINGS, pluginFolderPath);
        Assert.assertNotNull(stringLocationsImporter.createAssetsReader(new Mod(String.format("%s.esp", mod), isPluginMaster), FakeSPImporter.create()));
    }
}
