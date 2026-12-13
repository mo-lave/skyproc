/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package skyproc.assetsProcessing;

import java.io.IOException;
import java.util.zip.DataFormatException;
import lev.LShrinkArray;
import skyproc.SubStringPointer;

/**
 *
 * @author mo-lave
 */

public class StringAssetsReader {

    private static final int CHUNK_SIZE = 4;
    private final LShrinkArray in;
    private final int numRecords;

    public StringAssetsReader(LShrinkArray rawContent, String strings) throws IOException, DataFormatException {
        in = rawContent;
        numRecords = in.extractInt(CHUNK_SIZE);
        final int bytes4To8 = CHUNK_SIZE;
        in.skip(bytes4To8);
    }

    private int getRecordsSize() {
        return numRecords * 8 + 8;
    }

    public skyproc.Mod registerPluginStringLocations(skyproc.Mod plugin, SubStringPointer.Files file) {
        for (int i = 0; i < this.numRecords; i++) {
            var keyLocation = in.extractInt(CHUNK_SIZE);
            var valueLocation = in.extractInt(CHUNK_SIZE) + getRecordsSize();
            plugin.registerString(file, keyLocation, valueLocation);
        }
        return plugin;
    } 
}