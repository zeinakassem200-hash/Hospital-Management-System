package Pharmacy;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.nio.file.Path;
import java.util.List;

public class PharmacyPanel extends JPanel {
    private final PharmacyService service; private final DefaultTableModel model; private final JTable table; private final JTextField search=new JTextField(18);
    public PharmacyPanel(Path dataDirectory) throws IOException {
        service=new PharmacyService(dataDirectory); setLayout(new BorderLayout(10,10)); setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT)); top.add(new JLabel("Search medicine:")); top.add(search); JButton find=new JButton("Search"); JButton all=new JButton("Show All"); JButton add=new JButton("Add Medicine"); JButton stock=new JButton("Add Stock"); JButton dispense=new JButton("Dispense Stock"); JButton prescription=new JButton("Create Prescription"); JButton pending=new JButton("Pending Prescriptions"); top.add(find);top.add(all);top.add(add);top.add(stock);top.add(dispense);top.add(prescription);top.add(pending); add(top,BorderLayout.NORTH);
        model=new DefaultTableModel(new String[]{"ID","Medicine","Category","Stock","Reorder Level","Unit Price","Expiry","Alert"},0){public boolean isCellEditable(int r,int c){return false;}}; table=new JTable(model); add(new JScrollPane(table),BorderLayout.CENTER);
        find.addActionListener(e->refresh(search.getText())); all.addActionListener(e->refresh("")); add.addActionListener(e->addMedicine()); stock.addActionListener(e->changeStock(true)); dispense.addActionListener(e->changeStock(false)); prescription.addActionListener(e->createPrescription()); pending.addActionListener(e->showPending()); refresh("");
    }
    private void refresh(String query){model.setRowCount(0); for(Medicine m:service.getMedicines()) if(m.getName().toLowerCase().contains(query.trim().toLowerCase())) {String alert=m.isExpired()?"EXPIRED":m.isExpiringSoon()?"EXPIRING SOON":m.isLowStock()?"LOW STOCK":"In Stock"; model.addRow(new Object[]{m.getId(),m.getName(),m.getCategory(),m.getStock(),m.getReorderLevel(),String.format("%.2f",m.getUnitPrice()),m.getExpiryDate()==null?"-":m.getExpiryDate(),alert});}}
    private void addMedicine(){try{String name=JOptionPane.showInputDialog(this,"Medicine name:");if(name==null)return;String category=JOptionPane.showInputDialog(this,"Category:","Other");String s=JOptionPane.showInputDialog(this,"Initial stock:","0");if(s==null)return;int qty=Integer.parseInt(s);int reorder=Integer.parseInt(JOptionPane.showInputDialog(this,"Reorder level:","10"));double price=Double.parseDouble(JOptionPane.showInputDialog(this,"Unit price:","0"));String exp=JOptionPane.showInputDialog(this,"Expiry date (YYYY-MM-DD), leave empty if unknown:","");service.addMedicine(name,category,qty,reorder,price,exp==null||exp.isBlank()?null:LocalDate.parse(exp));refresh("");}catch(Exception ex){showError(ex);}}
    private void changeStock(boolean add){int row=table.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Select a medicine first");return;}try{String id=String.valueOf(model.getValueAt(row,0));int qty=Integer.parseInt(JOptionPane.showInputDialog(this,"Quantity:"));if(add)service.addStock(id,qty);else service.dispense(id,qty);refresh("");}catch(Exception ex){showError(ex);}}
    private void createPrescription(){int row=table.getSelectedRow();if(row<0){JOptionPane.showMessageDialog(this,"Select the prescribed medicine first");return;}try{String medicineId=String.valueOf(model.getValueAt(row,0));String patient=JOptionPane.showInputDialog(this,"Patient ID:");if(patient==null)return;String dosage=JOptionPane.showInputDialog(this,"Dosage (e.g. 500 mg):");if(dosage==null)return;String frequency=JOptionPane.showInputDialog(this,"Frequency (e.g. twice daily):");if(frequency==null)return;int quantity=Integer.parseInt(JOptionPane.showInputDialog(this,"Total quantity:","1"));String instructions=JOptionPane.showInputDialog(this,"Instructions:","");service.createPrescription(patient,medicineId,dosage,frequency,quantity,instructions);JOptionPane.showMessageDialog(this,"Prescription saved as PENDING");}catch(Exception ex){showError(ex);}}
    private void showPending(){
        java.util.List<Prescription> pending=service.getPrescriptions().stream().filter(p->p.getStatus().equals("PENDING")||p.getStatus().equals("PARTIALLY_FULFILLED")).toList();
        if(pending.isEmpty()){JOptionPane.showMessageDialog(this,"There are no open prescriptions");return;}
        String[] choices=pending.stream().map(p->p.getId()+" | Patient: "+p.getPatientId()+" | Medicine: "+p.getMedicineId()+" | Remaining: "+p.getRemainingQuantity()).toArray(String[]::new);
        String selected=(String)JOptionPane.showInputDialog(this,"Choose a prescription:","Prescriptions",JOptionPane.QUESTION_MESSAGE,null,choices,choices[0]);
        if(selected==null)return; String id=selected.substring(0,selected.indexOf(" |"));
        Object[] actions={"Fulfill quantity","Reject"}; int action=JOptionPane.showOptionDialog(this,"Choose action","Prescription",JOptionPane.DEFAULT_OPTION,JOptionPane.QUESTION_MESSAGE,null,actions,actions[0]);
        try { if(action==0){String value=JOptionPane.showInputDialog(this,"Quantity to dispense:");if(value==null)return;service.dispensePrescriptionQuantity(id,Integer.parseInt(value));JOptionPane.showMessageDialog(this,"Quantity dispensed. Remaining quantity updated.");}
        else if(action==1){String reason=JOptionPane.showInputDialog(this,"Reason for rejection:");if(reason==null)return;service.rejectPrescription(id,reason);JOptionPane.showMessageDialog(this,"Prescription rejected.");} refresh(""); }
        catch(Exception ex){showError(ex);}
    }
    private void showError(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"Operation failed",JOptionPane.ERROR_MESSAGE);}
}
