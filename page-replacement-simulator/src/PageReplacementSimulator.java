import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.*;
import java.util.List;

public class PageReplacementSimulator extends JFrame {
    private final JTextField sequenceField;
    private final JSpinner framesSpinner;
    private final JTextArea outputArea;
    private final ChartPanel chartPanel;

    public PageReplacementSimulator() {
        super("Simulador de Algoritmos de Substituição de Páginas");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Simulador de Substituição de Páginas");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        root.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Cadeia de páginas:"), gbc);

        sequenceField = new JTextField("7, 0, 1, 2, 0, 3, 0, 4, 2, 3, 0, 3, 2");
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1;
        formPanel.add(sequenceField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Molduras de página:"), gbc);

        framesSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 10, 1));
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1;
        formPanel.add(framesSpinner, gbc);

        JButton runButton = new JButton("Executar simulação");
        runButton.addActionListener(e -> runSimulation());
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 1;
        formPanel.add(runButton, gbc);

        root.add(formPanel, BorderLayout.CENTER);

        outputArea = new JTextArea(8, 30);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 14));

        chartPanel = new ChartPanel();

        JPanel bottom = new JPanel(new BorderLayout(10, 10));
        bottom.add(new JScrollPane(outputArea), BorderLayout.NORTH);
        bottom.add(chartPanel, BorderLayout.CENTER);
        root.add(bottom, BorderLayout.SOUTH);

        setContentPane(root);
        runSimulation();
    }

    private void runSimulation() {
        try {
            int[] pages = parseSequence(sequenceField.getText());
            int frames = (int) framesSpinner.getValue();

            LinkedHashMap<String, Integer> results = new LinkedHashMap<>();
            results.put("FIFO", fifo(pages, frames));
            results.put("LRU", lru(pages, frames));
            results.put("Relógio", clock(pages, frames));
            results.put("Ótimo", optimal(pages, frames));

            StringBuilder sb = new StringBuilder();
            sb.append("Sequência: ").append(Arrays.toString(pages)).append("\n");
            sb.append("Molduras: ").append(frames).append("\n\n");
            int method = 1;
            for (Map.Entry<String, Integer> entry : results.entrySet()) {
                sb.append("Método ").append(method).append(" - ")
                        .append(entry.getKey()).append(" - ")
                        .append(entry.getValue()).append(" faltas de página\n");
                method++;
            }
            outputArea.setText(sb.toString());
            chartPanel.setResults(results);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro de entrada", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static int[] parseSequence(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Digite uma cadeia de páginas.");
        }
        String[] parts = input.split("[,\\s]+");
        int[] pages = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                pages[i] = Integer.parseInt(parts[i].trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("A cadeia deve conter apenas números inteiros separados por vírgula ou espaço.");
            }
        }
        return pages;
    }

    public static int fifo(int[] pages, int capacity) {
        Queue<Integer> queue = new LinkedList<>();
        Set<Integer> memory = new HashSet<>();
        int faults = 0;

        for (int page : pages) {
            if (!memory.contains(page)) {
                faults++;
                if (memory.size() == capacity) {
                    int removed = queue.poll();
                    memory.remove(removed);
                }
                memory.add(page);
                queue.add(page);
            }
        }
        return faults;
    }

    public static int lru(int[] pages, int capacity) {
        LinkedHashMap<Integer, Integer> memory = new LinkedHashMap<>(capacity, 0.75f, true);
        int faults = 0;

        for (int page : pages) {
            if (!memory.containsKey(page)) {
                faults++;
                if (memory.size() == capacity) {
                    Integer leastRecentlyUsed = memory.keySet().iterator().next();
                    memory.remove(leastRecentlyUsed);
                }
            }
            memory.put(page, page);
        }
        return faults;
    }

    public static int clock(int[] pages, int capacity) {
        int[] frames = new int[capacity];
        boolean[] referenceBits = new boolean[capacity];
        Arrays.fill(frames, -1);
        int pointer = 0;
        int faults = 0;

        for (int page : pages) {
            int index = find(frames, page);
            if (index != -1) {
                referenceBits[index] = true;
            } else {
                faults++;
                while (referenceBits[pointer]) {
                    referenceBits[pointer] = false;
                    pointer = (pointer + 1) % capacity;
                }
                frames[pointer] = page;
                referenceBits[pointer] = true;
                pointer = (pointer + 1) % capacity;
            }
        }
        return faults;
    }

    public static int optimal(int[] pages, int capacity) {
        List<Integer> memory = new ArrayList<>();
        int faults = 0;

        for (int i = 0; i < pages.length; i++) {
            int page = pages[i];
            if (!memory.contains(page)) {
                faults++;
                if (memory.size() < capacity) {
                    memory.add(page);
                } else {
                    int replaceIndex = -1;
                    int farthestUse = -1;
                    for (int j = 0; j < memory.size(); j++) {
                        int nextUse = nextUseIndex(pages, i + 1, memory.get(j));
                        if (nextUse == -1) {
                            replaceIndex = j;
                            break;
                        }
                        if (nextUse > farthestUse) {
                            farthestUse = nextUse;
                            replaceIndex = j;
                        }
                    }
                    memory.set(replaceIndex, page);
                }
            }
        }
        return faults;
    }

    private static int nextUseIndex(int[] pages, int start, int page) {
        for (int i = start; i < pages.length; i++) {
            if (pages[i] == page) return i;
        }
        return -1;
    }

    private static int find(int[] frames, int page) {
        for (int i = 0; i < frames.length; i++) {
            if (frames[i] == page) return i;
        }
        return -1;
    }

    static class ChartPanel extends JPanel {
        private LinkedHashMap<String, Integer> results = new LinkedHashMap<>();

        public ChartPanel() {
            setPreferredSize(new Dimension(850, 300));
            setBackground(Color.WHITE);
        }

        public void setResults(LinkedHashMap<String, Integer> results) {
            this.results = results;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (results == null || results.isEmpty()) return;

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            int left = 70;
            int bottom = height - 55;
            int top = 35;
            int chartHeight = bottom - top;
            int barWidth = 90;
            int gap = 45;
            int max = Collections.max(results.values());

            g2.setColor(Color.BLACK);
            g2.drawString("Comparativo de faltas de página", left, 20);
            g2.drawLine(left, bottom, width - 30, bottom);
            g2.drawLine(left, top, left, bottom);

            int x = left + 45;
            for (Map.Entry<String, Integer> entry : results.entrySet()) {
                int value = entry.getValue();
                int barHeight = (int) ((value / (double) max) * (chartHeight - 20));
                int y = bottom - barHeight;

                g2.setColor(new Color(52, 120, 246));
                g2.fillRect(x, y, barWidth, barHeight);
                g2.setColor(Color.BLACK);
                g2.drawRect(x, y, barWidth, barHeight);
                g2.drawString(String.valueOf(value), x + 36, y - 6);
                g2.drawString(entry.getKey(), x + 14, bottom + 22);

                x += barWidth + gap;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PageReplacementSimulator().setVisible(true));
    }
}
