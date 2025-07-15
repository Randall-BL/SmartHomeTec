// dashboard.component.ts
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Chart, registerables } from 'chart.js';
import { DashboardService } from '../../../services/dashboard.service';
import { HttpClientModule } from '@angular/common/http';
@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    FormsModule, HttpClientModule
  ],
  providers: [DashboardService],
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  constructor(private dashboardService: DashboardService) {
    Chart.register(...registerables);
  }

  ngOnInit() {
    this.loadAverageDevicesPerUser();
    this.loadTotalDevices();
    this.loadTotalDevicesByRegion();
    this.loadDevicesList();
    this.loadUnassignedDevices();
  }

  loadAverageDevicesPerUser() {
    this.dashboardService.getAverageDevicesPerUser().subscribe(
      averageDevices => {
        this.createPieChart('myPieChart1', ['Average Devices per User'], [averageDevices]);
      },
      error => {
        console.error('Error al obtener la cantidad promedio de dispositivos por usuario:', error);
      }
    );
  }

  loadTotalDevices() {
    this.dashboardService.getTotalDevices().subscribe(
      totalDevices => {
        this.dashboardService.getUnassignedDevices().subscribe(
          unassignedDevices => {
            const totalUnassigned = unassignedDevices.length;
            const totalDevicesManaged = totalDevices + totalUnassigned;
            this.createPieChart('myPieChart2', ['Assigned Devices', 'Unassigned Devices'], [totalDevices, totalUnassigned]);
          },
          error => {
            console.error('Error al obtener la cantidad de dispositivos sin asignar:', error);
          }
        );
      },
      error => {
        console.error('Error al obtener la cantidad total de dispositivos asignados:', error);
      }
    );
  }

  loadTotalDevicesByRegion() {
    this.dashboardService.getTotalDevicesByRegion().subscribe(
      devicesByRegion => {
        const labels = devicesByRegion.map(region => region.region);
        const data = devicesByRegion.map(region => region.totalDevices);
        this.createPieChart('myPieChart3', labels, data);
      },
      error => {
        console.error('Error al obtener la cantidad total de dispositivos por región:', error);
      }
    );
  }

  loadDevicesList() {
    this.dashboardService.getDevicesList().subscribe(
      devicesList => {
        const totalDevices = devicesList.length;
        this.createPieChart('myPieChart4', ['Total Devices Registered'], [totalDevices]);
      },
      error => {
        console.error('Error al obtener la lista de dispositivos:', error);
      }
    );
  }

  loadUnassignedDevices() {
    this.dashboardService.getUnassignedDevices().subscribe(
      unassignedDevices => {
        const totalUnassigned = unassignedDevices.length;
        console.log('Total unassigned devices:', totalUnassigned);
      },
      error => {
        console.error('Error al obtener la cantidad de dispositivos sin asignar:', error);
      }
    );
  }

  createPieChart(chartId: string, labels: string[], data: number[]) {
    if (typeof document !== 'undefined') {
      const ctx = document.getElementById(chartId) as HTMLCanvasElement;
      if (ctx) {
        new Chart(ctx, {
          type: 'pie',
          data: {
            labels: labels,
            datasets: [{
              data: data,
              backgroundColor: ['#4e73df', '#1cc88a', '#36b9cc', '#f6c23e'],
            }],
          },
          options: {
            responsive: true,
            maintainAspectRatio: false,
            plugins: {
              legend: {
                position: 'bottom'
              }
            }
          },
        });
      } else {
        console.warn(`No se encontró el elemento con id ${chartId} para crear el gráfico`);
      }
    } else {
    }
  } }