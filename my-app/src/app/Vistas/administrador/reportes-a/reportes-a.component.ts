import { Component } from '@angular/core';
import { Router } from '@angular/router';
import * as XLSX from 'xlsx';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';
import { DistribuidoresService } from '../../../services/distribuidor.service';
import { CommonModule } from '@angular/common';  // Asegúrate de importar CommonModule

@Component({
  selector: 'app-reportes-a',
  standalone: true,
  imports: [
    FormsModule,
    HttpClientModule,
    CommonModule,  // Asegúrate de incluir CommonModule aquí
  ],
  templateUrl: './reportes-a.component.html',
  styleUrls: ['./reportes-a.component.css'],
  providers: [DistribuidoresService],
})
export class ReportesAComponent {
  productos: any[] = [];  // Aquí guardaremos la lista de productos

  constructor(
    private router: Router,
    private distribuidoresService: DistribuidoresService
  ) {}

  ngOnInit() {
    this.distribuidoresService.getDistribuidoresConProductos().subscribe(
      (data) => {
        console.log(data);  // Para verificar la estructura recibida
        this.productos = [];

        // Iterar sobre cada distribuidor y "desempaquetar" los productos
        data.forEach((distribuidor: any) => {
          if (distribuidor.dispositivos && distribuidor.cantidad) {
            distribuidor.dispositivos.forEach((dispositivo: string, index: number) => {
              this.productos.push({
                Nombre: dispositivo,
                Cantidad: distribuidor.cantidad[index],
                Distribuidor: distribuidor.nombre,
                Region: distribuidor.region
              });
            });
          }
        });

        console.log(this.productos);  // Verificar la lista transformada
      },
      (error) => {
        console.error('Error al obtener los productos:', error);
      }
    );
  }

  exportarReporte() {
    // Crear la estructura inicial del Excel con los encabezados
    const data: any[] = [['Distribuidor', 'Región', 'Producto', 'Cantidad']];

    // Recorrer la lista de productos para agregar filas
    this.productos.forEach((producto: any) => {
      data.push([producto.Distribuidor, producto.Region, producto.Nombre, producto.Cantidad]);
    });

    // Crear el worksheet y el workbook para exportar
    const worksheet = XLSX.utils.aoa_to_sheet(data);
    const workbook = XLSX.utils.book_new();
    XLSX.utils.book_append_sheet(workbook, worksheet, 'Reporte');

    // Exportar el archivo con el nombre 'reporte_distribuidores.xlsx'
    XLSX.writeFile(workbook, 'reporte_distribuidores.xlsx');
  }

  backToAdmin() {
    this.router.navigate(['/sidenavA']);
  }
}
