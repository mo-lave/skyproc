/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package skyproc.unifiedManagement;

import skyproc.SPImporter;
import skyproc.gui.SUM;

/**
 * Interface that allows your SkyProc program to be automatically detected and loaded into SkyProc Unified Manager.
 * Extend this interface to support mod managers.
 * @author mo-lave
 */
public interface IConfigurableSkyprocUnifiedManager extends SUM {
    /**
     *
     * @return The configurable SkyProc importer instance. Program arguments are stored here.
     */
    public SPImporter getSPImporter();
}
