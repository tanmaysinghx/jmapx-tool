export type NodeType =
  | 'APPLICATION'
  | 'MODULE'
  | 'PACKAGE'
  | 'CLASS'
  | 'METHOD'
  | 'FRAMEWORK_COMPONENT'
  | 'RESOURCE';

export type EdgeType =
  | 'CONTAINS'
  | 'EXTENDS'
  | 'IMPLEMENTS'
  | 'CALLS'
  | 'DEPENDS_ON'
  | 'EXPOSES';

export type ConfidenceLevel = 'EXACT' | 'POSSIBLE' | 'UNKNOWN';

export interface Evidence {
  opcode?: string;
  descriptor?: string;
  instruction?: string;
  sourceFile?: string;
  lineNumber?: number;
  annotation?: string;
}

export interface GraphNode {
  id: string;
  type: NodeType;
  label: string;
  package?: string;
  parent?: string | null;
  attributes?: Record<string, any>;
}

export interface GraphEdge {
  id: string;
  source: string;
  target: string;
  type: EdgeType;
  confidence: ConfidenceLevel;
  evidence?: Evidence;
  attributes?: Record<string, any>;
}

export interface GraphMetadata {
  applicationName: string;
  applicationType: string;
  generatedAt: string;
  summary: {
    totalNodes: number;
    totalEdges: number;
    totalClasses: number;
  };
}

export interface ApplicationGraph {
  schemaVersion: string;
  metadata: GraphMetadata;
  nodes: GraphNode[];
  edges: GraphEdge[];
}
