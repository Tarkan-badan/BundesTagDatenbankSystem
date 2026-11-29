package org.texttechnology.ppr.badan.export;

import java.util.List;
import org.texttechnology.ppr.badan.data.Abgeordneter;
import org.texttechnology.ppr.badan.exceptions.ExportException;

/**
 * Exports all objects (member and speeches) into a output format.
 * This allows for scaleability
 */
public interface Exporter {

    /**
     * Exports the given members and their speeches into a target folder.
     * @param abgeordnete the members that should be exported
     * @param ausgabePfad the target folder
     * @throws ExportException if there is a issue with the export
     */
    void exportiere(List<Abgeordneter> abgeordnete, String ausgabePfad) throws ExportException;
}
