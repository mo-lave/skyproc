/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package skyproc.assetsProcessing;

import java.io.IOException;
import java.util.zip.DataFormatException;
import skyproc.Mod;
import skyproc.SPImporter;

/**
 *
 * @author mo-lave
 */
public interface IStringLocationsImporter {

    public StringAssetsReader createAssetsReader(Mod plugin, SPImporter spImporter) throws IOException, DataFormatException;
    
}
