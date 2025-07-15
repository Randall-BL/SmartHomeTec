import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class PedidoService {
  private apiUrl = 'http://localhost:5094/api/Pedidos';  // URL correcta

  constructor(private http: HttpClient) {}

  crearPedido(pedidoData: { emailCliente: string, nombreDispositivo: string }): Observable<any> {
    console.log("URL para crear el pedido DESDE EL SERVICE: ", this.apiUrl);
    console.log("Datos para el pedido enviados al backend:", pedidoData);

    return this.http.post<any>(this.apiUrl, pedidoData);  // URL correcta sin duplicación
  }
  

  // Método para obtener todos los pedidos (GET)
  obtenerPedidos(): Observable<any> {
    return this.http.get(this.apiUrl);
  }

  // Método para obtener un pedido específico por su ID (GET)
  obtenerPedido(id: number): Observable<any> {
    const url = `${this.apiUrl}/${id}`;
    console.log('URL para obtener el pedido:', url);  // Verificar la URL
    return this.http.get(url);
  }
}
