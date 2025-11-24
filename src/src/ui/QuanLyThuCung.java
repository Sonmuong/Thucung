// ⭐ THÊM VÀO PHẦN createFilterPanel() của QuanLyThuCung.java
// Thêm đoạn code này vào sau nút "Thêm thú cưng"

private JPanel createFilterPanel() {
    RoundedPanel mainFilterArea = new RoundedPanel(15, filterBg);
    mainFilterArea.setLayout(new GridBagLayout());
    mainFilterArea.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
    mainFilterArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.insets = new Insets(5, 5, 5, 5);

    // Search Field
    JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
    searchPanel.setOpaque(false);
    JLabel searchIcon = createLabel(" 🔍 ", 16, pinkDarkText, true);
    searchField = new JTextField("Tìm kiếm...");
    searchField.setPreferredSize(new Dimension(300, 100));
    searchField.setFont(new Font("SansSerif", Font.PLAIN, 15));
    searchField.setForeground(Color.GRAY);
    searchField.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 10));
    searchPanel.setBorder(new RoundedBorder(18, new Color(245, 210, 220)));
    searchPanel.add(searchIcon, BorderLayout.WEST);
    searchPanel.add(searchField, BorderLayout.CENTER);
    
    searchField.addFocusListener(new FocusAdapter() {
        @Override
        public void focusGained(FocusEvent e) {
            if (searchField.getText().equals("Tìm kiếm...")) {
                searchField.setText("");
                searchField.setForeground(Color.BLACK);
            }
        }
        @Override
        public void focusLost(FocusEvent e) {
            if (searchField.getText().isEmpty()) {
                searchField.setText("Tìm kiếm...");
                searchField.setForeground(Color.GRAY);
            }
        }
    });

    gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.0;
    mainFilterArea.add(searchPanel, gbc);

    // ⭐ PANEL CHỨA 2 NÚT: THÊM VÀ EXPORT
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    buttonPanel.setOpaque(false);
    
    // Nút Thêm thú cưng
    JButton addBtn = createRoundedButton("Thêm thú cưng", btnBg, Color.WHITE, 150, 70);
    addBtn.addActionListener(e -> handleAddPet());
    buttonPanel.add(addBtn);
    
    // ⭐ NÚT EXPORT MỚI
    JButton exportBtn = createRoundedButton("Xuất Excel", new Color(76, 175, 80), Color.WHITE, 150, 70);
    exportBtn.addActionListener(e -> handleExport());
    buttonPanel.add(exportBtn);
    
    gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.0;
    mainFilterArea.add(buttonPanel, gbc);

    // Filter Combobox (giữ nguyên phần còn lại)
    cbSpecies = createRoundedComboBox(new String[]{"Giống","Mèo","Chó","Chuột","Thỏ"}, 10, 170, 50);
    cbStatus = createRoundedComboBox(new String[]{"Tình trạng","Đã bán","Chưa bán"}, 10, 170, 50);
    cbPrice = createRoundedComboBox(new String[]{"Giá bán (VND)",">= 5.000.000","<= 5.000.000"}, 10, 170, 50);

    JPanel filterItems = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
    filterItems.setOpaque(false);
    filterItems.add(cbSpecies); 
    filterItems.add(cbStatus); 
    filterItems.add(cbPrice);

    gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 1.0; gbc.anchor = GridBagConstraints.WEST;
    mainFilterArea.add(filterItems, gbc);

    // Filter Button
    JButton filterBtn = createRoundedButton("Lọc", new Color(255, 230, 235), pinkDarkText, 80, 40);
    gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.0; gbc.anchor = GridBagConstraints.EAST;
    mainFilterArea.add(filterBtn, gbc);
    
    filterBtn.addActionListener(e -> handleFilterClick());
    searchField.addActionListener(e -> handleSearchEnter());

    JPanel wrapper = new JPanel(new BorderLayout());
    wrapper.setOpaque(false);
    wrapper.add(mainFilterArea, BorderLayout.CENTER);
    wrapper.setAlignmentX(Component.CENTER_ALIGNMENT);
    return wrapper;
}

// ⭐ THÊM PHƯƠNG THỨC XỬ LÝ EXPORT
private void handleExport() {
    // Hiển thị dialog chọn loại xuất
    String[] options = {"Chỉ thú đã bán", "Tất cả thú cưng", "Hủy"};
    int choice = JOptionPane.showOptionDialog(
        this,
        "Bạn muốn xuất dữ liệu nào?",
        "Xuất dữ liệu",
        JOptionPane.YES_NO_CANCEL_OPTION,
        JOptionPane.QUESTION_MESSAGE,
        null,
        options,
        options[0]
    );
    
    if (choice == 0) { // Chỉ thú đã bán
        List<QuanLyPET> soldPets = petDAO.getAllPets().stream()
            .filter(pet -> pet.getTinhTrang() != null && 
                          pet.getTinhTrang().equalsIgnoreCase("Đã bán"))
            .collect(java.util.stream.Collectors.toList());
        
        util.ExportUtil.exportSoldPetsToCSV(soldPets, this);
        
    } else if (choice == 1) { // Tất cả thú cưng
        List<QuanLyPET> allPets = petDAO.getAllPets();
        util.ExportUtil.exportAllPetsToCSV(allPets, this);
    }
}