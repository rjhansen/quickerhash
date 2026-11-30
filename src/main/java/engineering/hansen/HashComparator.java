package engineering.hansen;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.util.Objects;
import java.util.regex.Pattern;

public class HashComparator extends JPanel {
    final int SZ = 64;
    final JTextArea data = makeHashArea();
    final JTextArea exemplar = makeHashArea();
    final JLabel okBad = new JLabel();
    final FlatSVGIcon okIcon = new FlatSVGIcon(Objects.requireNonNull(this.getClass().getResource("/icons/ok.svg"))).derive(SZ, SZ);
    final FlatSVGIcon badIcon = new FlatSVGIcon(Objects.requireNonNull(this.getClass().getResource("/icons/bad.svg"))).derive(SZ, SZ);
    final JButton copy = new JButton();
    final Pattern pattern = Pattern.compile("^\\s*([a-zA-Z0-9_-]+:)?\\s*([a-fA-F0-9]+)\\s*$");

    JTextArea getData() {
        return data;
    }

    JTextArea getExemplar() {
        return exemplar;
    }

    JButton getCopy() {
        return copy;
    }

    /**
     * A text area that word-wraps hashes at the spaces formatHash() inserts
     * between 8-digit blocks, so the whole hash is visible without horizontal
     * scrolling. Tab/Shift-Tab move focus instead of inserting a tab.
     */
    private static JTextArea makeHashArea() {
        var area = new JTextArea(4, 0);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
        area.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);
        return area;
    }

    private static JScrollPane wrapInScrollPane(JTextArea area, String title) {
        var scroll = new JScrollPane(area,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(new TitledBorder(title));
        return scroll;
    }

    HashComparator() {
        setLayout(new BorderLayout());

        copy.setIcon(new FlatSVGIcon(Objects.requireNonNull(this.getClass().getResource("/icons/copy-clipboard.svg"))).derive(SZ, SZ));
        copy.addActionListener(_ -> {
                    var stringSelection = new StringSelection(data.getText());
                    Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                    clipboard.setContents(stringSelection, null);
                });
        copy.setToolTipText("Copy the computed hash to the clipboard");
        okBad.setToolTipText("Shows whether the expected hash matches the computed hash");

        data.setFont(AllTabs.getMonospaceFont(12));
        data.setEditable(false);
        data.setToolTipText("The hash is displayed here grouped in blocks of eight hexadecimal digits");

        exemplar.setFont(AllTabs.getMonospaceFont(12));
        exemplar.setToolTipText("Enter the hash to match against here");
        ((AbstractDocument) exemplar.getDocument()).setDocumentFilter(AllTabs.hexOrSpaceFilter());

        var scrData = wrapInScrollPane(data, "Hash value");
        var scrExem = wrapInScrollPane(exemplar, "Expected hash value");
        add(okBad, BorderLayout.WEST);
        add(copy, BorderLayout.EAST);

        var box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.PAGE_AXIS));
        box.add(scrData);
        box.add(scrExem);
        add(box, BorderLayout.CENTER);

        Runnable update = () -> {
            String actual = data.getText().replace(" ", "");
            var matcher = pattern.matcher(exemplar.getText().replace(" ", ""));
            var icon = (matcher.matches() && actual.equalsIgnoreCase(matcher.group(2))) ? okIcon : badIcon;
            SwingUtilities.invokeLater(() -> okBad.setIcon(icon));
        };
        var listener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                update.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                update.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                update.run();
            }
        };
        data.getDocument().addDocumentListener(listener);
        exemplar.getDocument().addDocumentListener(listener);
        update.run();
    }
}
