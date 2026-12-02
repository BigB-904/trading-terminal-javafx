package io.github.bigb904.tradingterminal.ui;

import javafx.print.PageLayout;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.transform.Scale;
import javafx.stage.Window;

/**
 * Prints a node through the system print dialog, scaled to fit one page.
 * Choosing a PDF printer (for example "Microsoft Print to PDF") saves a PDF.
 * The original buttons only showed a "done" message without printing anything.
 */
public final class Printing {
    private Printing() {}

    public static void print(Window owner, Node node, String jobName) {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            Dialogs.warn(owner, "Print", "No printer is set up on this computer.");
            return;
        }
        job.getJobSettings().setJobName(jobName);
        if (!job.showPrintDialog(owner)) {
            job.cancelJob();
            return;
        }
        PageLayout layout = job.getJobSettings().getPageLayout();
        double width = node.getBoundsInParent().getWidth();
        double height = node.getBoundsInParent().getHeight();
        double factor = Math.min(1.0, Math.min(layout.getPrintableWidth() / width, layout.getPrintableHeight() / height));
        Scale scale = new Scale(factor, factor);
        node.getTransforms().add(scale);
        boolean printed = job.printPage(layout, node);
        node.getTransforms().remove(scale);
        if (printed) {
            job.endJob();
        } else {
            Dialogs.warn(owner, "Print", "The page could not be sent to the printer.");
        }
    }
}
