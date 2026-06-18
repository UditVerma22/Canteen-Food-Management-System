import { create } from 'zustand';
import api from '../utils/api';
import toast from 'react-hot-toast';

const useMenuStore = create((set, get) => ({
  items: [],
  filteredItems: [],
  categories: ['All', 'Snacks', 'Meals', 'Drinks', 'Desserts'],
  selectedCategory: 'All',
  searchQuery: '',
  isLoading: false,
  error: null,
  page: 1,
  totalPages: 1,

  fetchMenuItems: async (includeUnavailable = false, page = 1, category = 'All', search = '') => {
    set({ isLoading: true, error: null });
    try {
      let url = `/menu?page=${page}&limit=8`;
      if (!includeUnavailable) url += '&available=true';
      if (category !== 'All') url += `&category=${category}`;
      if (search) url += `&search=${search}`;

      const response = await api.get(url);
      const items = response.data.data;
      
      set({ 
        items: items, 
        filteredItems: items,
        page: response.data.page || 1,
        totalPages: response.data.totalPages || 1,
        selectedCategory: category,
        searchQuery: search,
        isLoading: false 
      });
    } catch (error) {
      console.error('Error fetching menu items:', error);
      set({ 
        error: error.response?.data?.message || 'Failed to fetch menu items',
        isLoading: false 
      });
      toast.error('Failed to load menu');
    }
  },

  filterByCategory: (category) => {
    const { searchQuery } = get();
    // Reset to page 1 on filter
    get().fetchMenuItems(false, 1, category, searchQuery);
  },

  searchItems: (query) => {
    const { selectedCategory } = get();
    // Reset to page 1 on search
    get().fetchMenuItems(false, 1, selectedCategory, query);
  },

  setPage: (page) => {
    const { selectedCategory, searchQuery } = get();
    get().fetchMenuItems(false, page, selectedCategory, searchQuery);
  },

  addMenuItem: async (itemData) => {
    try {
      await api.post('/menu', itemData);
      get().fetchMenuItems(true); // Refetch admin items
      toast.success('Menu item added successfully');
      return { success: true };
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to add item';
      toast.error(message);
      return { success: false, message };
    }
  },

  updateMenuItem: async (id, itemData) => {
    try {
      await api.put(`/menu/${id}`, itemData);
      get().fetchMenuItems(true, get().page); // Refetch current page
      toast.success('Menu item updated successfully');
      return { success: true };
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to update item';
      toast.error(message);
      return { success: false, message };
    }
  },

  deleteMenuItem: async (id) => {
    try {
      await api.delete(`/menu/${id}`);
      get().fetchMenuItems(true, get().page); // Refetch current page
      toast.success('Menu item deleted successfully');
      return { success: true };
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to delete item';
      toast.error(message);
      return { success: false, message };
    }
  },
}));

export default useMenuStore;
