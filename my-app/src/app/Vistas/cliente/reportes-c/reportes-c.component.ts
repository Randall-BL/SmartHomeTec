import { Component, OnInit } from '@angular/core';
import { Chart, registerables } from 'chart.js';
import { FormsModule } from '@angular/forms';
import { ReportesService } from '../../../services/reporte.service';
import { HttpClientModule } from '@angular/common/http';
import { AuthService } from '../../../services/auth.service';

@Component({
  selector: 'app-reportes-c',
  standalone: true,
  imports: [
    FormsModule,
    HttpClientModule  // Asegúrate de importar HttpClientModule
  ],
  providers: [ReportesService],  // Agrega el provider del servicio aquí
  templateUrl: './reportes-c.component.html',
  styleUrls: ['./reportes-c.component.css']
})
export class ReportesCComponent implements OnInit {

  constructor(private reportesService: ReportesService, private authService: AuthService) {
    Chart.register(...registerables);
  }

  ngOnInit() {
    // Obtener el email del cliente logueado desde AuthService
    const emailCliente = this.authService.getClienteEmail();

    if (emailCliente) {
      this.reportesService.getReporte(emailCliente).subscribe(
        (response) => {
          console.log("Datos del reporte recibidos:", response); // Para depurar los datos recibidos

          if (response && response.length > 0) {
            // Transformar los datos recibidos para adaptarse a los gráficos
            const reporteConsumoMensual = this.getConsumoMensualPromedio(response);
            const periodosMayorUso = this.getPeriodosMayorUso(response);
            const tiposDispositivosMayorUso = this.getTiposDispositivosMayorUso(response);

            // Crear los gráficos si los datos están presentes
            if (reporteConsumoMensual.labels.length && reporteConsumoMensual.data.length) {
              this.createBarChart(
                'myBarChart',
                reporteConsumoMensual.labels,
                reporteConsumoMensual.data
              );
            } else {
              console.error('Formato incorrecto en el reporteConsumoMensual:', reporteConsumoMensual);
            }

            if (periodosMayorUso.labels.length && periodosMayorUso.data.length) {
              this.createPieChart(
                'myPieChart2',
                periodosMayorUso.labels,
                periodosMayorUso.data
              );
            } else {
              console.error('Formato incorrecto en periodosMayorUso:', periodosMayorUso);
            }

            if (tiposDispositivosMayorUso.labels.length && tiposDispositivosMayorUso.data.length) {
              this.createPieChart(
                'myPieChart3',
                tiposDispositivosMayorUso.labels,
                tiposDispositivosMayorUso.data
              );
            } else {
              console.error('Formato incorrecto en tiposDispositivosMayorUso:', tiposDispositivosMayorUso);
            }
          } else {
            console.error('No se recibieron datos de la API o los datos están vacíos');
          }
        },
        (error) => {
          console.error('Error al obtener los reportes:', error);
        }
      );
    } else {
      console.error('No se pudo obtener el email del cliente logueado');
    }
  }

  // Nueva función para calcular el promedio del consumo mensual
  getConsumoMensualPromedio(reportes: any[]): { labels: string[], data: number[] } {
    let consumoTotal = 0;
    let count = 0;

    // Suponiendo que cada reporte tiene una propiedad 'periodosDeMayorUso'
    reportes.forEach(reporte => {
      if (reporte.periodosDeMayorUso && reporte.periodosDeMayorUso.length > 0) {
        const consumo = reporte.periodosDeMayorUso.reduce((sum: number, periodo: any) => sum + (periodo.consumo || 0), 0);
        if (consumo > 0) {
          consumoTotal += consumo;
          count++;
        }
      }
    });

    const promedio = count > 0 ? consumoTotal / count : 0;

    return { labels: ['Consumo Promedio'], data: [promedio] };
  }

  getPeriodosMayorUso(reportes: any[]): { labels: string[], data: number[] } {
    const periodos = {
      'Mañana': 0,
      'Tarde': 0,
      'Noche': 0
    };

    reportes.forEach(reporte => {
      if (reporte.periodosDeMayorUso) {
        reporte.periodosDeMayorUso.forEach((periodo: any) => {
          const horaInicio = new Date(periodo.periodo.split(' - ')[0]).getHours();
          if (horaInicio >= 6 && horaInicio < 12) {
            periodos.Mañana += periodo.consumo;
          } else if (horaInicio >= 12 && horaInicio < 18) {
            periodos.Tarde += periodo.consumo;
          } else {
            periodos.Noche += periodo.consumo;
          }
        });
      }
    });

    return {
      labels: Object.keys(periodos),
      data: Object.values(periodos)
    };
  }

  getTiposDispositivosMayorUso(reportes: any[]): { labels: string[], data: number[] } {
    const tipos: { [key: string]: number } = {};

    reportes.forEach(reporte => {
      if (reporte.consumoMensual != null && reporte.consumoMensual > 0) {
        if (tipos[reporte.tipoDispositivo]) {
          tipos[reporte.tipoDispositivo] += reporte.consumoMensual;
        } else {
          tipos[reporte.tipoDispositivo] = reporte.consumoMensual;
        }
      }
    });

    return {
      labels: Object.keys(tipos),
      data: Object.values(tipos)
    };
  }

  createBarChart(chartId: string, labels: string[], data: number[]) {
    const canvas = document.getElementById(chartId) as HTMLCanvasElement;
    if (canvas) {
      const ctx = canvas.getContext('2d');
      if (ctx) {
        new Chart(ctx, {
          type: 'bar',
          data: {
            labels: labels,
            datasets: [{
              label: 'Consumo Promedio',
              data: data,
              backgroundColor: '#4e73df',
            }],
          },
          options: {
            responsive: true,
            maintainAspectRatio: false,
            scales: {
              x: {
                title: {
                  display: true,
                  text: 'Meses del Año'
                }
              },
              y: {
                beginAtZero: true,
                title: {
                  display: true,
                  text: 'Consumo Promedio (kWh)'
                }
              }
            }
          },
        });
      } else {
        console.error(`Context not found for canvas element with id '${chartId}'`);
      }
    } else {
      console.error(`Canvas element with id '${chartId}' not found.`);
    }
  }

  createPieChart(chartId: string, labels: string[], data: number[]) {
    const canvas = document.getElementById(chartId) as HTMLCanvasElement;
    if (canvas) {
      const ctx = canvas.getContext('2d');
      if (ctx) {
        new Chart(ctx, {
          type: 'pie',
          data: {
            labels: labels,
            datasets: [{
              data: data,
              backgroundColor: ['#4e73df', '#1cc88a', '#36b9cc'],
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
        console.error(`Context not found for canvas element with id '${chartId}'`);
      }
    } else {
      console.error(`Canvas element with id '${chartId}' not found.`);
    }
  }

  getMesDeFecha(fecha: string): string {
    const meses = [
      'Enero', 'Febrero', 'Marzo', 'Abril', 'Mayo', 'Junio',
      'Julio', 'Agosto', 'Septiembre', 'Octubre', 'Noviembre', 'Diciembre'
    ];
    const fechaObj = new Date(fecha);
    if (!isNaN(fechaObj.getTime())) {
      return meses[fechaObj.getMonth()];
    }
    return '';
  }
}
