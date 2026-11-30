package com.clothingstore;
import javax.swing.*;import javax.swing.event.*;import javax.swing.table.*;import java.awt.*;import java.math.*;import java.sql.*;import java.util.*;

public class SalePanel extends JPanel implements DataSync.Refreshable {
 private final JComboBox<Item> customers=new JComboBox<>(),employees=new JComboBox<>();
 private final JSpinner count=new JSpinner(new SpinnerNumberModel(1,1,10000,1));
 private final JTextField search=new JTextField();
 private final DefaultTableModel catalogModel=new DefaultTableModel(new Object[]{"Mã biến thể","Sản phẩm","Kích cỡ","Màu sắc","Giá bán","Tồn kho"},0){public boolean isCellEditable(int r,int c){return false;}};
 private final JTable catalog=new JTable(catalogModel);
 private final java.util.List<Item> catalogItems=new ArrayList<>();private TableRowSorter<DefaultTableModel> sorter;
 private java.util.List<Object[]> lastCatalog, lastCustomers, lastEmployees;
 private boolean loading, pending, makingSale;
 private final DefaultTableModel cartModel=new DefaultTableModel(new Object[]{"Mã biến thể","Tên sản phẩm","Kích cỡ","Màu sắc","Số lượng","Đơn giá","Thành tiền"},0){public boolean isCellEditable(int r,int c){return false;}};
 private final JTable cart=new JTable(cartModel);private final JLabel totalLabel=new JLabel("0 đ");private final JLabel matches=new JLabel("0 biến thể");
 static class Item{int id;String name;BigDecimal price;int stock;String size,color;Item(int id,String n,BigDecimal p,int stock,String size,String color){this.id=id;name=n;price=p;this.stock=stock;this.size=size;this.color=color;}public String toString(){return name;}}
 public SalePanel(){super(new BorderLayout(14,14));setBackground(Style.BG);setBorder(BorderFactory.createEmptyBorder(21,23,21,23));
  JPanel head=Style.panel(new BorderLayout());head.add(Style.heading("Bán hàng",""),BorderLayout.WEST);JButton reload=Style.button("Làm mới dữ liệu",false);head.add(reload,BorderLayout.EAST);add(head,BorderLayout.NORTH);
  JPanel content=Style.panel(new BorderLayout(13,13));
  JPanel picker=Style.card(new BorderLayout(0,12));JPanel searchHead=Style.panel(new BorderLayout(12,0));searchHead.add(new JLabel("Tìm sản phẩm:"),BorderLayout.WEST);
  Style.textField(search);Style.combo(customers);Style.combo(employees);Style.spinner(count);search.setPreferredSize(new Dimension(330,38));search.putClientProperty("JTextField.placeholderText","Tên, mã sản phẩm, kích cỡ, màu sắc");searchHead.add(search,BorderLayout.CENTER);picker.add(searchHead,BorderLayout.NORTH);
  Style.table(catalog);sorter=new TableRowSorter<>(catalogModel);catalog.setRowSorter(sorter);picker.add(Style.scroll(catalog),BorderLayout.CENTER);
  JPanel choose=Style.panel(new FlowLayout(FlowLayout.LEFT,10,2));choose.add(matches);choose.add(new JLabel("    Số lượng:"));choose.add(count);JButton add=Style.button("Thêm sản phẩm vào giỏ hàng",true);choose.add(add);picker.add(choose,BorderLayout.SOUTH);content.add(picker,BorderLayout.CENTER);
  JPanel right=Style.card(new BorderLayout(0,12));right.setPreferredSize(new Dimension(445,250));
  JPanel form=Style.panel(new GridLayout(0,1,4,5));JLabel headline=new JLabel("THÔNG TIN THANH TOÁN");headline.setFont(new Font("Segoe UI",Font.BOLD,13));form.add(headline);form.add(new JLabel("Khách hàng"));form.add(customers);form.add(new JLabel("Nhân viên bán hàng"));form.add(employees);right.add(form,BorderLayout.NORTH);
  Style.table(cart);cart.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);int[] widths={90,165,74,95,85,115,130};for(int i=0;i<widths.length;i++)cart.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);right.add(Style.scroll(cart),BorderLayout.CENTER);
  JPanel bottom=Style.panel(new BorderLayout(0,10));JPanel buttons=Style.panel(new FlowLayout(FlowLayout.LEFT,7,0));JButton remove=Style.button("Xóa sản phẩm đã chọn",false),clear=Style.button("Xóa toàn bộ giỏ hàng",false);buttons.add(remove);buttons.add(clear);bottom.add(buttons,BorderLayout.NORTH);
  JPanel summary=Style.panel(new BorderLayout());summary.add(Style.sub("TỔNG TIỀN THANH TOÁN"),BorderLayout.WEST);totalLabel.setFont(new Font("Segoe UI",Font.BOLD,24));totalLabel.setForeground(Style.BLUE);summary.add(totalLabel,BorderLayout.EAST);bottom.add(summary,BorderLayout.CENTER);JButton checkout=Style.button("Xác nhận bán hàng và lập hóa đơn",true);bottom.add(checkout,BorderLayout.SOUTH);right.add(bottom,BorderLayout.SOUTH);content.add(right,BorderLayout.EAST);add(content,BorderLayout.CENTER);
  search.getDocument().addDocumentListener(new DocumentListener(){public void insertUpdate(DocumentEvent e){filter();}public void removeUpdate(DocumentEvent e){filter();}public void changedUpdate(DocumentEvent e){filter();}});
  add.addActionListener(e->addItem());search.addActionListener(e->{if(catalog.getRowCount()>0){catalog.setRowSelectionInterval(0,0);addItem();}});catalog.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting())count.setValue(1);});
  catalog.addMouseListener(new java.awt.event.MouseAdapter(){public void mouseClicked(java.awt.event.MouseEvent e){if(e.getClickCount()==2)addItem();}});
  remove.addActionListener(e->{int r=cart.getSelectedRow();if(r>=0){cartModel.removeRow(cart.convertRowIndexToModel(r));updateTotal();}});clear.addActionListener(e->{cartModel.setRowCount(0);updateTotal();});reload.addActionListener(e->refreshData());checkout.addActionListener(e->checkout());
 }
 private void filter(){String s=search.getText().trim();if(s.isEmpty())sorter.setRowFilter(null);else sorter.setRowFilter(RowFilter.regexFilter("(?i)"+java.util.regex.Pattern.quote(s),0,1,2,3));matches.setText(catalog.getRowCount()+" biến thể phù hợp");}
 @Override public void refreshData() {
  if(makingSale)return;
  if(loading){pending=true;return;}
  loading=true;
  new SwingWorker<java.util.List<java.util.List<Object[]>>,Void>(){
   @Override protected java.util.List<java.util.List<Object[]>> doInBackground() throws Exception {
    try(Connection conn=Db.open()) {
     return java.util.List.of(
       DataQueries.read(conn,"SELECT bt.MaBienThe,sp.TenSP,sp.GiaBan,bt.SoLuongTon,bt.Size,bt.MauSac FROM BIEN_THE_SAN_PHAM bt JOIN SAN_PHAM sp ON bt.MaSP=sp.MaSP ORDER BY sp.TenSP,bt.Size,bt.MauSac"),
       DataQueries.read(conn,"SELECT MaKH,HoTen FROM KHACH_HANG ORDER BY HoTen"),
       DataQueries.read(conn,"SELECT MaNV,HoTen FROM NHAN_VIEN ORDER BY HoTen")
     );
    }
   }
   @Override protected void done(){
    try {
     java.util.List<java.util.List<Object[]>> rows=get();
     DataSync.online();
     applyData(rows.get(0),rows.get(1),rows.get(2));
    } catch(Exception ex) {
     Throwable reason=ex.getCause();
     DataSync.failure(SalePanel.this, reason instanceof Exception e ? e : ex);
    } finally {
     loading=false;
     if(pending){pending=false;refreshData();}
    }
   }
  }.execute();
 }

 private void applyData(java.util.List<Object[]> variants,java.util.List<Object[]> customerRows,java.util.List<Object[]> employeeRows){
  if(!DataSync.sameRows(lastCatalog,variants)){
   Integer selectedVariant=null;
   int selected=catalog.getSelectedRow();
   if(selected>=0)selectedVariant=((Number)catalog.getValueAt(selected,0)).intValue();
   catalogModel.setRowCount(0);catalogItems.clear();
   for(Object[] row:variants){
    Item it=new Item(((Number)row[0]).intValue(),row[1].toString(),(BigDecimal)row[2],((Number)row[3]).intValue(),row[4].toString(),row[5].toString());
    catalogItems.add(it);catalogModel.addRow(new Object[]{it.id,it.name,it.size,it.color,it.price,it.stock});
   }
   lastCatalog=variants;
   filter();
   if(selectedVariant!=null)for(int i=0;i<catalogModel.getRowCount();i++){
    if(selectedVariant.equals(((Number)catalogModel.getValueAt(i,0)).intValue())){
     int viewRow=catalog.convertRowIndexToView(i);
     if(viewRow>=0)catalog.setRowSelectionInterval(viewRow,viewRow);
     break;
    }
   }
  }
  if(!DataSync.sameRows(lastCustomers,customerRows)){
   int selectedCustomer=selectedComboId(customers);
   customers.removeAllItems();
   customers.addItem(new Item(0,"Khách lẻ",BigDecimal.ZERO,0,null,null));
   for(Object[] row:customerRows) customers.addItem(new Item(((Number)row[0]).intValue(),row[1].toString(),BigDecimal.ZERO,0,null,null));
   restoreSelection(customers,selectedCustomer);
   lastCustomers=customerRows;
  }
  if(!DataSync.sameRows(lastEmployees,employeeRows)){
   int selectedEmployee=selectedComboId(employees);
   employees.removeAllItems();
   for(Object[] row:employeeRows) employees.addItem(new Item(((Number)row[0]).intValue(),row[1].toString(),BigDecimal.ZERO,0,null,null));
   restoreSelection(employees,selectedEmployee);
   lastEmployees=employeeRows;
  }
 }
 private static int selectedComboId(JComboBox<Item> box){
  Item item=(Item)box.getSelectedItem();return item==null?-1:item.id;
 }
 private static void restoreSelection(JComboBox<Item> box,int id){
  for(int i=0;i<box.getItemCount();i++)if(box.getItemAt(i).id==id){box.setSelectedIndex(i);return;}
  if(box.getItemCount()>0)box.setSelectedIndex(0);
 }
 private void addItem(){int row=catalog.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Vui lòng chọn một biến thể sản phẩm trong danh sách kết quả tìm kiếm.");return;}int idx=catalog.convertRowIndexToModel(row);Item it=catalogItems.get(idx);int qty=(Integer)count.getValue();int existing=0,cartIndex=-1;
  for(int i=0;i<cartModel.getRowCount();i++)if(((Number)cartModel.getValueAt(i,0)).intValue()==it.id){existing=((Number)cartModel.getValueAt(i,4)).intValue();cartIndex=i;break;}
  if(qty+existing>it.stock){JOptionPane.showMessageDialog(this,"Số lượng yêu cầu lớn hơn tồn kho hiện có ("+it.stock+"). Vui lòng kiểm tra lại.","Không đủ hàng",JOptionPane.WARNING_MESSAGE);return;}
  BigDecimal amount=it.price.multiply(BigDecimal.valueOf(qty+existing));Object[] data={it.id,it.name,it.size,it.color,qty+existing,it.price,amount};if(cartIndex>=0){for(int j=0;j<data.length;j++)cartModel.setValueAt(data[j],cartIndex,j);}else cartModel.addRow(data);updateTotal();
 }
 private BigDecimal total(){BigDecimal sum=BigDecimal.ZERO;for(int i=0;i<cartModel.getRowCount();i++)sum=sum.add((BigDecimal)cartModel.getValueAt(i,6));return sum;}
 private void updateTotal(){totalLabel.setText(Style.money(total()));}
 private void checkout(){if(cartModel.getRowCount()==0){JOptionPane.showMessageDialog(this,"Giỏ hàng đang trống. Vui lòng thêm ít nhất một sản phẩm.");return;}Item customer=(Item)customers.getSelectedItem(),employee=(Item)employees.getSelectedItem();if(employee==null){JOptionPane.showMessageDialog(this,"Vui lòng tạo hoặc chọn nhân viên bán hàng.");return;}
  if(JOptionPane.showConfirmDialog(this,"Xác nhận thanh toán " + Style.money(total()) + " cho " + cartModel.getRowCount() + " dòng sản phẩm?","Xác nhận lập hóa đơn",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
  makingSale=true;
  try(Connection conn=Db.open()){conn.setAutoCommit(false);try{
   int invoiceId;try(PreparedStatement ps=conn.prepareStatement("INSERT INTO HOA_DON(MaKH,MaNV,TongTien) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){if(customer==null||customer.id==0)ps.setNull(1,Types.INTEGER);else ps.setInt(1,customer.id);ps.setInt(2,employee.id);ps.setBigDecimal(3,total());ps.executeUpdate();try(ResultSet keys=ps.getGeneratedKeys()){if(!keys.next())throw new SQLException("Không lấy được mã hóa đơn mới.");invoiceId=keys.getInt(1);}}
   for(int i=0;i<cartModel.getRowCount();i++){
    int variantId=((Number)cartModel.getValueAt(i,0)).intValue(),qty=((Number)cartModel.getValueAt(i,4)).intValue();BigDecimal price=(BigDecimal)cartModel.getValueAt(i,5);
    try(PreparedStatement ps=conn.prepareStatement("SELECT SoLuongTon FROM BIEN_THE_SAN_PHAM WHERE MaBienThe=? FOR UPDATE")){ps.setInt(1,variantId);try(ResultSet rs=ps.executeQuery()){if(!rs.next()||rs.getInt(1)<qty)throw new SQLException("Sản phẩm có mã biến thể "+variantId+" đã hết hoặc không đủ tồn kho.");}}
    try(PreparedStatement ps=conn.prepareStatement("UPDATE BIEN_THE_SAN_PHAM SET SoLuongTon=SoLuongTon-? WHERE MaBienThe=?")){ps.setInt(1,qty);ps.setInt(2,variantId);ps.executeUpdate();}
    try(PreparedStatement ps=conn.prepareStatement("INSERT INTO CHI_TIET_HOA_DON(MaHD,MaBienThe,SoLuong,DonGia,ThanhTien) VALUES(?,?,?,?,?)")){ps.setInt(1,invoiceId);ps.setInt(2,variantId);ps.setInt(3,qty);ps.setBigDecimal(4,price);ps.setBigDecimal(5,price.multiply(BigDecimal.valueOf(qty)));ps.executeUpdate();}
   }
   conn.commit();cartModel.setRowCount(0);updateTotal();JOptionPane.showMessageDialog(this,"Đã lập hóa đơn số "+invoiceId+" thành công.","Thanh toán thành công",JOptionPane.INFORMATION_MESSAGE);
  }catch(Exception ex){conn.rollback();throw ex;}finally{conn.setAutoCommit(true);}
  }catch(Exception ex){error(ex);return;}finally{makingSale=false;}
  DataSync.changed();
 }
 private void error(Exception e){JOptionPane.showMessageDialog(this,"Không thể hoàn thành thao tác: "+e.getMessage(),"Lỗi bán hàng hoặc cơ sở dữ liệu",JOptionPane.ERROR_MESSAGE);}
}
