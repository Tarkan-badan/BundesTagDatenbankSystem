package org.texttechnology.ppr.badan.export;

import java.util.List;
import org.texttechnology.ppr.badan.data.Abgeordneter;
import org.texttechnology.ppr.badan.exceptions.ExportException;


public interface Exporter {

    void exportiere(List<Abgeordneter> abgeordnete, String ausgabePfad) throws ExportException;
}
