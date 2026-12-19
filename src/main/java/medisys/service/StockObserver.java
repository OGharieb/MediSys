package medisys.service;

import medisys.model.Medicine;

public interface StockObserver {

    public void onLowStock(Medicine medicine);

}
