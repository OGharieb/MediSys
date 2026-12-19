package medisys.service.decorator;

public class ConsultationBill implements BillComponent {
    private final String doctorName;
    private final double consultationFee;
    public ConsultationBill(String doctorName, double consultationFee){
        if(doctorName==null||doctorName.isBlank()){
            throw new IllegalArgumentException("Doctor name is required");
        }
        if(consultationFee<0){
            throw new IllegalArgumentException("Consultation fee cannot be negative");
        }

        this.doctorName=doctorName;
        this.consultationFee=consultationFee;
    }
    @Override
    public double getCost(){
        return consultationFee;
    }
    @Override
    public String getDescription(){
        return "Consultation - " + doctorName + " (EGP " + consultationFee + ")";
    }
}
