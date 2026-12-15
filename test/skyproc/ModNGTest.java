/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

import java.io.File;
import java.nio.file.Path;
import org.testng.Assert;
import org.testng.annotations.Test;
import skyproc.directoryHelpers.PathHelper;

/**
 *
 * @author mo-lave
 */
public class ModNGTest {
    
    public ModNGTest() {
    }
    
    @Test
    public void testExport_SupportsExportingToCustomInstllationLocation() throws Exception {
        final String patchPlugin = "TestPatch.esp";
        File patchPluginFile = createPatchPluginFile(patchPlugin);
        
        patchPluginFile.delete();
        
        Mod mod = new Mod(patchPlugin, false, createMaster());
        
        SPGlobal.setGlobalPatch(mod);
        var exporter = mod.export(FakeSPImporter.create());
        
        Assert.assertTrue(patchPluginFile.exists());
        Assert.assertFalse(exporter.hasExportErrors());
        
        patchPluginFile.delete();
    }

    protected File createPatchPluginFile(final String patchPlugin) {
        final Path dataPath = PathHelper.getPathOf("Validation Files", "TestGameInstallation", "Data");
        return dataPath.resolve(patchPlugin).toFile();
    }

    protected ModListing createMaster() {
        var prerequisite = "TestMod.esp";
        return new ModListing(prerequisite);
    }
    
    @Test
    public void testExport_ModAfterExportReportsError_NonExistentGameinstallationPath() throws Exception {
        final String patchPlugin = "TestPatch.esp";
        
        Mod mod = new Mod(patchPlugin, false, createMaster());
        
        SPGlobal.setGlobalPatch(mod);
        
        var importer = FakeSPImporter.createDefaultImporter(null, null);
        var exporter = mod.export(importer);
        
        Assert.assertTrue(exporter.hasExportErrors());
    }
}
