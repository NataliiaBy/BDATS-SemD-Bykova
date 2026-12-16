package home.semd.app;

import home.semd.graf.TypProhlidky;
import home.semd.model.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PROGGRAF extends JFrame {
    private SilnicniSit sit = new SilnicniSit();
    private final JTextField jmeno = field("jmeno", 14);
    private final JTextField obyvatel = field("obyvatel", 10);
    private final JComboBox<String> od = new JComboBox<>();
    private final JComboBox<String> doMesta = new JComboBox<>();
    private final JTextField cislo = field("cislo", 9);
    private final JComboBox<TridaKomunikace> trida = new JComboBox<>(TridaKomunikace.values());
    private final JComboBox<String> start = new JComboBox<>();
    private final JComboBox<TypProhlidky> typ = new JComboBox<>(TypProhlidky.values());
    private final JTextArea vystup = new JTextArea(7, 40);
    private final JLabel stav = new JLabel("0 mest, 0 komunikaci");
    private final DefaultTableModel mesta = model("Mesto", "Pocet obyvatel", "Hledani sousedu");
    private final DefaultTableModel silnice = model("Od", "Do", "Cislo", "Trida");
    private final Platno platno = new Platno();
    private List<String> posledniPruchod = List.of();
    private final JTabbedPane taby = new JTabbedPane();
    private boolean obnovujiVybery;

    public PROGGRAF() {
        super("Silnicni sit - Semestralni prace D");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel obsah = new JPanel(new BorderLayout(10, 10));
        obsah.setBorder(new EmptyBorder(12, 12, 12, 12));
        JPanel formular = new JPanel();
        formular.setLayout(new BoxLayout(formular, BoxLayout.Y_AXIS));
        JPanel soubory = row();
        soubory.add(button("Nacist CSV", "load", this::nactiSoubor));
        soubory.add(button("Ulozit sit", "saveGraph", this::ulozSit));
        soubory.add(button("Ulozit vystup", "saveOutput", this::ulozVystup));
        soubory.add(button("Ukazkovy graf", "example", () -> {
            if (potvrdNahradu()) { sit = SilnicniSit.priklad(); aktualizuj(); zprava(sit.vypis()); }
        }));
        soubory.add(Box.createHorizontalStrut(12));
        soubory.add(stav);
        formular.add(soubory);

        JPanel mesto = row();
        mesto.setBorder(BorderFactory.createTitledBorder("Mesto / vrchol"));
        mesto.add(new JLabel("Jmeno")); mesto.add(jmeno);
        mesto.add(new JLabel("Pocet obyvatel")); mesto.add(obyvatel);
        mesto.add(button("Vlozit mesto", "addCity", () -> {
            sit.vlozMesto(jmeno.getText(), Long.parseLong(obyvatel.getText().strip()));
            aktualizuj(); zprava("Mesto vlozeno.");
        }));
        mesto.add(button("Najit mesto", "findCity", () -> {
            Mesto m = sit.najdiMesto(jmeno.getText());
            if (m == null) { zprava("Mesto nebylo nalezeno."); return; }
            obyvatel.setText(String.valueOf(m.pocetObyvatel()));
            zprava(m.jmeno() + "\nPocet obyvatel: " + m.pocetObyvatel()
                    + "\nSousede: " + String.join(", ", sit.graf().sousede(m.klic())));
        }));
        mesto.add(button("Odebrat mesto", "removeCity", () -> {
            Mesto m = sit.najdiMesto(jmeno.getText());
            if (m == null) { zprava("Mesto nebylo nalezeno."); return; }
            if (JOptionPane.showConfirmDialog(this, "Odebrat mesto " + m.jmeno()
                    + " a vsechny jeho komunikace?", "Odebrat mesto", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
            sit.odeberMesto(m.jmeno()); aktualizuj(); zprava("Mesto a jeho komunikace odebrany.");
        }));
        formular.add(mesto);

        JPanel cesta = row();
        cesta.setBorder(BorderFactory.createTitledBorder("Komunikace / neorientovana hrana"));
        od.setName("od"); doMesta.setName("do"); trida.setName("trida");
        ItemListener zmenaMest = e -> {
            if (!obnovujiVybery && e.getStateChange() == ItemEvent.SELECTED) novaKomunikace();
        };
        od.addItemListener(zmenaMest);
        doMesta.addItemListener(zmenaMest);
        cesta.add(new JLabel("Od")); cesta.add(od);
        cesta.add(new JLabel("Do")); cesta.add(doMesta);
        cesta.add(new JLabel("Cislo")); cesta.add(cislo);
        cesta.add(new JLabel("Trida")); cesta.add(trida);
        cesta.add(button("Vlozit komunikaci", "addRoad", () -> {
            sit.vlozKomunikaci(vyber(od), vyber(doMesta), cislo.getText(), (TridaKomunikace) trida.getSelectedItem());
            aktualizuj(); novaKomunikace(); zprava("Komunikace vlozena.");
        }));
        cesta.add(button("Najit komunikaci", "findRoad", () -> {
            Komunikace k = sit.najdiKomunikaci(vyber(od), vyber(doMesta));
            if (k == null) { zprava("Komunikace nebyla nalezena."); return; }
            cislo.setText(k.cislo()); trida.setSelectedItem(k.trida());
            zprava(vyber(od) + " <-> " + vyber(doMesta) + "\n" + k.cislo() + " | " + k.trida());
        }));
        cesta.add(button("Odebrat komunikaci", "removeRoad", () -> {
            Komunikace k = sit.odeberKomunikaci(vyber(od), vyber(doMesta));
            aktualizuj(); novaKomunikace();
            zprava(k == null ? "Komunikace nebyla nalezena." : "Komunikace odebrana.");
        }));
        formular.add(cesta);

        JPanel prohlidka = row();
        prohlidka.setBorder(BorderFactory.createTitledBorder("Vrcholova prohlidka a tabulka sousedu"));
        start.setName("start"); typ.setName("typ");
        prohlidka.add(new JLabel("Start")); prohlidka.add(start);
        prohlidka.add(new JLabel("Prohlidka")); prohlidka.add(typ);
        prohlidka.add(button("Provest prohlidku", "traverse", this::prohlidka));
        prohlidka.add(button("Setridit sousedy", "sort", () -> {
            if (start.getSelectedIndex() <= 0) throw new IllegalArgumentException("Vyberte konkretni startovni mesto.");
            sit.graf().setridSousednosti(Mesto.klic(vyber(start)));
            obnovTabulky(); zprava("Tabulka sousedu setridena. Hledani je binarni.");
        }));
        prohlidka.add(button("Vypsat sit", "print", () -> zprava(sit.vypis())));
        formular.add(prohlidka);
        obsah.add(formular, BorderLayout.NORTH);

        JTable tabMesta = new JTable(mesta);
        tabMesta.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabMesta.setAutoCreateRowSorter(true);
        tabMesta.getSelectionModel().addListSelectionListener(e -> {
            int radek = tabMesta.getSelectedRow();
            if (!e.getValueIsAdjusting() && radek >= 0) {
                int index = tabMesta.convertRowIndexToModel(radek);
                jmeno.setText(String.valueOf(mesta.getValueAt(index, 0)));
                obyvatel.setText(String.valueOf(mesta.getValueAt(index, 1)));
                start.setSelectedItem(jmeno.getText());
            }
        });
        JTable tabSilnice = new JTable(silnice);
        tabSilnice.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabSilnice.setAutoCreateRowSorter(true);
        tabSilnice.getSelectionModel().addListSelectionListener(e -> {
            int radek = tabSilnice.getSelectedRow();
            if (!e.getValueIsAdjusting() && radek >= 0) {
                int index = tabSilnice.convertRowIndexToModel(radek);
                od.setSelectedItem(silnice.getValueAt(index, 0));
                doMesta.setSelectedItem(silnice.getValueAt(index, 1));
                cislo.setText(String.valueOf(silnice.getValueAt(index, 2)));
                trida.setSelectedItem(silnice.getValueAt(index, 3));
            }
        });
        taby.addTab("Graf", platno);
        taby.addTab("Mesta", new JScrollPane(tabMesta));
        taby.addTab("Komunikace", new JScrollPane(tabSilnice));
        vystup.setName("vystup");
        vystup.setEditable(false);
        vystup.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        JScrollPane output = new JScrollPane(vystup);
        output.setBorder(BorderFactory.createTitledBorder("Vystup"));
        JSplitPane rozdeleni = new JSplitPane(JSplitPane.VERTICAL_SPLIT, taby, output);
        rozdeleni.setResizeWeight(0.75);
        rozdeleni.setDividerLocation(360);
        obsah.add(rozdeleni, BorderLayout.CENTER);
        setContentPane(obsah);
        setSize(1120, 850);
        setMinimumSize(new Dimension(1000, 720));
        setLocationRelativeTo(null);
        aktualizuj();
    }

    private static JTextField field(String name, int width) {
        JTextField f = new JTextField(width); f.setName(name); return f;
    }
    private static JPanel row() { return new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5)); }
    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }
    private JButton button(String text, String name, Akce akce) {
        JButton b = new JButton(text); b.setName(name);
        b.addActionListener(e -> {
            try { akce.proved(); } catch (Exception ex) { zprava("Chyba: " + ex.getMessage()); }
        });
        return b;
    }
    @FunctionalInterface private interface Akce { void proved() throws Exception; }
    private void zprava(String text) { vystup.setText(text); vystup.setCaretPosition(0); }
    private String vyber(JComboBox<String> combo) {
        if (combo.getSelectedItem() == null) throw new IllegalArgumentException("Vyberte mesto.");
        return combo.getSelectedItem().toString();
    }

    private void prohlidka() {
        String pocatek = start.getSelectedIndex() <= 0 ? null : vyber(start);
        List<Mesto> mesta = sit.prohlidka(pocatek, (TypProhlidky) typ.getSelectedItem());
        posledniPruchod = mesta.stream().map(Mesto::klic).toList();
        List<String> radky = new ArrayList<>();
        radky.add(typ.getSelectedItem() + (pocatek == null ? " | Cely graf" : " | Start: " + pocatek));
        for (int i = 0; i < mesta.size(); i++) radky.add((i + 1) + ". " + mesta.get(i).jmeno());
        zprava(String.join("\n", radky));
        platno.repaint();
    }

    private void aktualizuj() {
        String predOd = (String) od.getSelectedItem();
        String predDo = (String) doMesta.getSelectedItem();
        String predStart = (String) start.getSelectedItem();
        obnovujiVybery = true;
        try {
            od.removeAllItems(); doMesta.removeAllItems(); start.removeAllItems();
            start.addItem("Cely graf");
            for (var v : sit.graf().vrcholy()) {
                od.addItem(v.data().jmeno()); doMesta.addItem(v.data().jmeno()); start.addItem(v.data().jmeno());
            }
            obnovVyber(od, predOd); obnovVyber(doMesta, predDo); obnovVyber(start, predStart);
        } finally {
            obnovujiVybery = false;
        }
        posledniPruchod = List.of();
        obnovTabulky();
    }

    private void novaKomunikace() {
        cislo.setText("");
        trida.setSelectedIndex(0);
    }

    private void obnovVyber(JComboBox<String> combo, String hodnota) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).equals(hodnota)) { combo.setSelectedIndex(i); return; }
        }
        if (combo.getItemCount() > 0) combo.setSelectedIndex(0);
    }

    private void obnovTabulky() {
        mesta.setRowCount(0); silnice.setRowCount(0);
        for (var v : sit.graf().vrcholy()) {
            mesta.addRow(new Object[]{v.data().jmeno(), v.data().pocetObyvatel(),
                sit.graf().jeSousednostSetridena(v.klic()) ? "Binarni" : "Sekvencni"});
        }
        for (var h : sit.graf().hrany()) {
            silnice.addRow(new Object[]{sit.graf().najdiVrchol(h.od()).jmeno(),
                sit.graf().najdiVrchol(h.doVrcholu()).jmeno(), h.data().cislo(), h.data().trida()});
        }
        stav.setText(mesta.getRowCount() + " mest, " + silnice.getRowCount() + " komunikaci");
        platno.repaint();
    }

    private boolean potvrdNahradu() {
        return sit.graf().vrcholy().isEmpty() || JOptionPane.showConfirmDialog(this,
                "Nahradit aktualni sit?", "Nacist sit", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION;
    }
    private Path cesta(boolean ulozit, String jmeno) {
        JFileChooser chooser = new JFileChooser(Path.of(".").toAbsolutePath().normalize().toFile());
        chooser.setSelectedFile(Path.of(jmeno).toFile());
        int volba = ulozit ? chooser.showSaveDialog(this) : chooser.showOpenDialog(this);
        if (volba != JFileChooser.APPROVE_OPTION) return null;
        Path soubor = chooser.getSelectedFile().toPath();
        if (ulozit && Files.exists(soubor) && JOptionPane.showConfirmDialog(this,
                "Prepsat soubor " + soubor.getFileName() + "?", "Ulozit", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return null;
        return soubor;
    }
    private void nactiSoubor() throws IOException {
        Path soubor = cesta(false, "sit.csv");
        if (soubor == null) return;
        SilnicniSit nova = SilnicniSit.nacti(soubor);
        if (!potvrdNahradu()) return;
        sit = nova; aktualizuj(); zprava("Sit nactena.\n\n" + sit.vypis());
    }
    private void ulozSit() throws IOException {
        Path soubor = cesta(true, "sit.csv");
        if (soubor != null) { sit.uloz(soubor); zprava("Sit ulozena do " + soubor); }
    }
    private void ulozVystup() throws IOException {
        Path soubor = cesta(true, "vystup.txt");
        if (soubor != null) Files.writeString(soubor, vystup.getText(), StandardCharsets.UTF_8);
    }

    private class Platno extends JPanel {
        Platno() { setBackground(Color.WHITE); setPreferredSize(new Dimension(900, 360)); }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            var vertices = sit.graf().vrcholy();
            if (vertices.isEmpty()) { g.dispose(); return; }
            Map<String, Point> body = new LinkedHashMap<>();
            int rx = Math.max(50, getWidth() / 2 - 100);
            int ry = Math.max(30, getHeight() / 2 - 50);
            for (int i = 0; i < vertices.size(); i++) {
                double uhel = -Math.PI / 2 + 2 * Math.PI * i / vertices.size();
                body.put(vertices.get(i).klic(), new Point(getWidth()/2 + (int)(rx*Math.cos(uhel)),
                        getHeight()/2 + (int)(ry*Math.sin(uhel))));
            }
            g.setStroke(new BasicStroke(2));
            for (var h : sit.graf().hrany()) {
                Point a = body.get(h.od()), b = body.get(h.doVrcholu());
                g.setColor(new Color(145, 153, 160)); g.drawLine(a.x, a.y, b.x, b.y);
                int x = (a.x+b.x)/2, y = (a.y+b.y)/2;
                int width = g.getFontMetrics().stringWidth(h.data().cislo());
                g.setColor(Color.WHITE); g.fillRect(x-width/2-3, y-13, width+6, 17);
                g.setColor(new Color(55, 65, 75)); g.drawString(h.data().cislo(), x-width/2, y);
            }
            for (var v : vertices) {
                Point point = body.get(v.klic());
                int order = posledniPruchod.indexOf(v.klic());
                g.setColor(order < 0 ? new Color(22, 118, 102) : new Color(161, 98, 7));
                g.fillOval(point.x-7, point.y-7, 14, 14);
                String text = (order < 0 ? "" : (order+1) + ". ") + v.data().jmeno();
                int width = g.getFontMetrics().stringWidth(text);
                int x = Math.max(5, Math.min(getWidth()-width-5, point.x-width/2));
                g.setColor(Color.WHITE); g.fillRect(x-2, point.y+9, width+4, 18);
                g.setColor(new Color(30, 40, 45)); g.drawString(text, x, point.y+23);
            }
            g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PROGGRAF().setVisible(true));
    }
}
