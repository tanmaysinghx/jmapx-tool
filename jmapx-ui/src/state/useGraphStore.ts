import { create } from 'zustand';
import type { ApplicationGraph, GraphNode, EdgeType, NodeType } from '../types/graph';

interface GraphState {
  graphData: ApplicationGraph | null;
  selectedNode: GraphNode | null;
  searchQuery: string;
  activeNodeTypes: Set<NodeType>;
  activeEdgeTypes: Set<EdgeType>;
  expandedNodeIds: Set<String>;
  layoutAlgorithm: 'cose' | 'breadthfirst' | 'circle' | 'concentric';
  isLoading: boolean;
  error: string | null;

  setGraphData: (data: ApplicationGraph) => void;
  setSelectedNode: (node: GraphNode | null) => void;
  setSearchQuery: (query: string) => void;
  toggleNodeType: (type: NodeType) => void;
  toggleEdgeType: (type: EdgeType) => void;
  toggleExpandNode: (nodeId: string) => void;
  setLayoutAlgorithm: (layout: 'cose' | 'breadthfirst' | 'circle' | 'concentric') => void;
  fetchGraphData: () => Promise<void>;
}

export const useGraphStore = create<GraphState>((set, get) => ({
  graphData: null,
  selectedNode: null,
  searchQuery: '',
  activeNodeTypes: new Set<NodeType>(['APPLICATION', 'MODULE', 'PACKAGE', 'CLASS', 'METHOD']),
  activeEdgeTypes: new Set<EdgeType>(['CONTAINS', 'EXTENDS', 'IMPLEMENTS', 'CALLS', 'DEPENDS_ON']),
  expandedNodeIds: new Set<String>(),
  layoutAlgorithm: 'cose',
  isLoading: true,
  error: null,

  setGraphData: (data) => set({ graphData: data, isLoading: false }),
  setSelectedNode: (node) => set({ selectedNode: node }),
  setSearchQuery: (query) => set({ searchQuery: query }),

  toggleNodeType: (type) => {
    const next = new Set(get().activeNodeTypes);
    if (next.has(type)) next.delete(type);
    else next.add(type);
    set({ activeNodeTypes: next });
  },

  toggleEdgeType: (type) => {
    const next = new Set(get().activeEdgeTypes);
    if (next.has(type)) next.delete(type);
    else next.add(type);
    set({ activeEdgeTypes: next });
  },

  toggleExpandNode: (nodeId) => {
    const next = new Set(get().expandedNodeIds);
    if (next.has(nodeId)) next.delete(nodeId);
    else next.add(nodeId);
    set({ expandedNodeIds: next });
  },

  setLayoutAlgorithm: (layout) => set({ layoutAlgorithm: layout }),

  fetchGraphData: async () => {
    set({ isLoading: true, error: null });
    try {
      const response = await fetch('/api/v1/graph');
      if (!response.ok) {
        throw new Error(`Failed to fetch application graph (HTTP ${response.status})`);
      }
      const data: ApplicationGraph = await response.json();
      set({ graphData: data, isLoading: false });
    } catch (err: any) {
      set({ error: err.message || 'Error fetching graph data', isLoading: false });
    }
  },
}));
