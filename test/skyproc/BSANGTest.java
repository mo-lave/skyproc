/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/EmptyTestNGTest.java to edit this template
 */
package skyproc;

import java.nio.file.Path;
import org.testng.Assert;
import org.testng.annotations.Test;
import skyproc.exceptions.*;

/**
 *
 * @author mo-lave
 */
public class BSANGTest {
   
    @Test
    public void testGetBSA_BSANotFound_LoggingDisabled_ReturnsNull() throws BadMod, MissingMaster {
        ModListing m = new ModListing("ccbgssse001-dummy.esm", false);
        String installationDirectory = Path.of("Validation Files", "TestGameInstallation").toString();
        var importer = FakeSPImporter.createDefaultImporter(installationDirectory, null);
        SPGlobal.logging(false);
        BSA result = BSA.getBSA(importer, m);
        Assert.assertNull(result);
    }
    
}
