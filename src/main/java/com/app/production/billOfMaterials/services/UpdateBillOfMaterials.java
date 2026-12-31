package com.app.production.billOfMaterials.services;

import com.app.production.common.BadRequestException;
import com.app.production.billOfMaterials.BillOfMaterials;
import com.app.production.billOfMaterials.BillOfMaterialsItem;
import com.app.production.billOfMaterials.BillOfMaterialsRepository;
import com.app.production.common.NotFoundException;
import lombok.RequiredArgsConstructor;
import com.app.production.billOfMaterials.dto.SaveBillOfMaterialsRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UpdateBillOfMaterials {
    private final BillOfMaterialsRepository boms;
    private final SendToAccountant sendToAccountant;

    @Transactional
    public BillOfMaterials update(Long id, SaveBillOfMaterialsRequest d) {
        var e = boms.findById(id).orElseThrow(() -> new NotFoundException("Bill of materials not found"));
        if (e.getProductionOrder().getOrderStatus().isAfter(com.app.production.productionOrder.enums.OrderStatus.BOM_SENT_TO_ACCOUNTANT)) {
            throw new BadRequestException("The money for this list has been disbursed, so it is locked");
        }
        e.setNotes(d.notes());
        e.getItems().clear();
        for (var item : d.items()) {
            BillOfMaterialsItem line = new BillOfMaterialsItem();
            line.setBillOfMaterials(e);
            line.setMaterialName(item.materialName());
            line.setQuantity(item.quantity());
            line.setUnit(item.unit());
            line.setEstimatedUnitCost(item.estimatedUnitCost());
            e.getItems().add(line);
        }
        boms.flush();
        // Not yet with the accountant (for example, rejected): saving sends it again.
        if (e.getProductionOrder().getOrderStatus() == com.app.production.productionOrder.enums.OrderStatus.BOM_PREPARED) {
            sendToAccountant.send(e.getProductionOrder());
        }
        return e;
    }
}
