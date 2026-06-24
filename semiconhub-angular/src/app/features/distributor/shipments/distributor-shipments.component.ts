import { Component, computed, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DistributorService } from '../distributor.service';

@Component({
  selector: 'app-distributor-shipments',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './distributor-shipments.component.html',
  styleUrls: ['../distributor-page-base.scss', './distributor-shipments.component.scss']
})
export class DistributorShipmentsComponent {
  private distributorService = inject(DistributorService);

  shipments = this.distributorService.shipments;
  hasShipments = computed(() => this.shipments().length > 0);

  deleteShipment(id: string) {
    this.distributorService.deleteShipment(id);
  }

  getShipmentStatus(status: string) {
    return {
      'status-success': status === 'Delivered',
      'status-warning': status === 'Processing',
      'status-info': status === 'In Transit'
    };
  }
}
