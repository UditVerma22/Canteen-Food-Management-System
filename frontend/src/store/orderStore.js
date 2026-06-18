import { create } from 'zustand';
import api from '../utils/api';
import toast from 'react-hot-toast';

const useOrderStore = create((set, get) => ({
  orders: [],
  allOrders: [],
  isLoading: false,
  error: null,
  
  userOrdersPage: 1,
  userOrdersTotalPages: 1,
  
  adminOrdersPage: 1,
  adminOrdersTotalPages: 1,

  createOrder: async (items) => {
    set({ isLoading: true, error: null });
    try {
      const totalAmount = items.reduce((sum, item) => sum + (item.price * item.quantity), 0);
      
      const orderItems = items.map(item => ({
        itemId: item.id,
        quantity: item.quantity,
        price: item.price
      }));

      const response = await api.post('/orders', { 
        totalAmount: totalAmount,
        items: orderItems 
      });
      const newOrder = response.data.data;
      if (newOrder.items && typeof newOrder.items === 'string') {
        newOrder.items = JSON.parse(newOrder.items);
      }
      
      set({ 
        orders: [newOrder, ...get().orders],
        isLoading: false 
      });
      
      toast.success('Order placed successfully!');
      return { success: true, order: newOrder };
    } catch (error) {
      set({ isLoading: false });
      const message = error.response?.data?.message || 'Failed to create order';
      toast.error(message);
      return { success: false, message };
    }
  },

  fetchUserOrders: async (page = 1) => {
    const previousOrders = get().orders;
    set({ isLoading: true, error: null });
    try {
      const response = await api.get(`/orders/user?page=${page}&limit=10`);
      
      const orders = response.data.data.map(order => ({
        ...order,
        items: typeof order.items === 'string' ? JSON.parse(order.items) : order.items
      }));
      
      // Check for status changes
      if (previousOrders.length > 0 && page === get().userOrdersPage) {
        orders.forEach(newOrder => {
          const oldOrder = previousOrders.find(o => o.id === newOrder.id);
          if (oldOrder && oldOrder.status !== newOrder.status) {
            toast.success(`Order status updated to ${newOrder.status}!`, { duration: 5000 });
          }
        });
      }
      
      set({ 
        orders: orders,
        userOrdersPage: response.data.page || 1,
        userOrdersTotalPages: response.data.totalPages || 1,
        isLoading: false 
      });
    } catch (error) {
      set({ 
        error: error.response?.data?.message || 'Failed to fetch orders',
        isLoading: false 
      });
      toast.error('Failed to load orders');
    }
  },

  fetchAllOrders: async (page = 1) => {
    const previousCount = get().allOrders.length;
    set({ isLoading: true, error: null });
    try {
      const response = await api.get(`/orders/admin?page=${page}&limit=10`);
      const orders = response.data.data.map(order => ({
        ...order,
        items: typeof order.items === 'string' ? JSON.parse(order.items) : order.items
      }));
      
      if (orders.length > previousCount && page === get().adminOrdersPage) {
        const newOrdersCount = orders.length - previousCount;
        toast.success(`${newOrdersCount} new order${newOrdersCount > 1 ? 's' : ''} received!`, { duration: 4000 });
      }
      
      set({ 
        allOrders: orders,
        adminOrdersPage: response.data.page || 1,
        adminOrdersTotalPages: response.data.totalPages || 1,
        isLoading: false 
      });
    } catch (error) {
      set({ 
        error: error.response?.data?.message || 'Failed to fetch orders',
        isLoading: false 
      });
      toast.error('Failed to load orders');
    }
  },

  updateOrderStatus: async (orderId, status) => {
    try {
      const response = await api.put(`/orders/${orderId}/status`, { status });
      const updatedOrder = response.data.data;
      if (updatedOrder.items && typeof updatedOrder.items === 'string') {
        updatedOrder.items = JSON.parse(updatedOrder.items);
      }
      
      set({
        allOrders: get().allOrders.map(order =>
          order.id === orderId ? updatedOrder : order
        )
      });
      
      toast.success('Order status updated');
      return { success: true };
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to update status';
      toast.error(message);
      return { success: false, message };
    }
  },

  adminStats: { totalOrders: 0, todayOrders: 0, todaySales: 0, activeOrders: 0 },

  fetchOrderStats: async () => {
    try {
      const response = await api.get('/orders/admin/stats');
      set({ adminStats: response.data.data });
    } catch (error) {
      console.error('Failed to fetch stats:', error);
    }
  },

  sseConnection: null,

  initializeSSE: () => {
    const token = localStorage.getItem('token');
    if (!token) return;

    if (get().sseConnection) return;

    const eventSource = new EventSource(`${import.meta.env.VITE_API_URL}/orders/stream?token=${token}`);
    
    eventSource.onmessage = (event) => {
      const data = JSON.parse(event.data);
      
      if (data.type === 'status_update') {
        const updatedOrder = data.order;
        if (updatedOrder.items && typeof updatedOrder.items === 'string') {
          updatedOrder.items = JSON.parse(updatedOrder.items);
        }
        
        set((state) => {
          const orderExistsInOrders = state.orders.some(o => o.id === updatedOrder.id);
          const orderExistsInAllOrders = state.allOrders.some(o => o.id === updatedOrder.id);
          
          return {
            // Only update existing orders in user's view (new orders are added by createOrder)
            orders: orderExistsInOrders 
              ? state.orders.map(o => o.id === updatedOrder.id ? updatedOrder : o)
              : state.orders,
            // For admin view, add new orders to the list if they don't exist
            allOrders: orderExistsInAllOrders
              ? state.allOrders.map(o => o.id === updatedOrder.id ? updatedOrder : o)
              : [updatedOrder, ...state.allOrders]
          };
        });
        
        // Only toast if it's a state change for the current user's order
        // In a real app, we'd distinguish between admin and user toasts properly
        toast.success(`Order #${updatedOrder.id} status is now: ${updatedOrder.status}!`, { duration: 5000, icon: '🔔' });
      }
    };
    
    set({ sseConnection: eventSource });
  },

  closeSSE: () => {
    const { sseConnection } = get();
    if (sseConnection) {
      sseConnection.close();
      set({ sseConnection: null });
    }
  },
}));

export default useOrderStore;
