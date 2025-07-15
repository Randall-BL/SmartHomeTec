import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class FacturaService {
  private apiUrl = 'http://localhost:5094/api/Facturas';  // Ajusta esta URL según la configuración de tu backend

  constructor(private http: HttpClient) {}

  // Método para crear una factura asociada a un pedido
  generarFactura(pedidoId: number): Observable<any> {
    const url = `${this.apiUrl}/generarFactura?pedidoId=${pedidoId}`;
    console.log('URL para generar factura:', url);  // Log para depuración
    return this.http.post(url, null);  // El cuerpo del POST está vacío porque estamos usando un parámetro en la URL
  }

  // Método para obtener todas las facturas (GET)
  obtenerFacturas(): Observable<any> {
    return this.http.get(this.apiUrl);
  }

  // Método para obtener una factura específica por su ID (GET)
  obtenerFactura(id: number): Observable<any> {
    const url = `${this.apiUrl}/${id}`;
    return this.http.get(url);
  }
}
