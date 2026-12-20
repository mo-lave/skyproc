/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

import java.io.File;
import java.nio.file.Path;
import org.testng.Assert;
import org.testng.annotations.Test;
import skyproc.Mod.HEDR;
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
    
    @Test
    public void testHEDR_Version_1_7() throws Exception {
        // Why: HEDR version is 0.94 for older files, 1.7 for more recent ones.
        // LOOT will show a warning for version 0.94 headers
        // Reference: http://web.archive.org/web/20250418112341/https://en.uesp.net/wiki/Skyrim_Mod:Mod_File_Format/TES4
        var header = new HEDR();
        Assert.assertEquals(header.getVersion(), 1.70, 0.001);
    }
}
