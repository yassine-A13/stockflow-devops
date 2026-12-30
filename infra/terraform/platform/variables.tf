variable "location" {
  description = "Must be one of the regions allowed for your subscription."
  type        = string
  default     = "spaincentral"
}

variable "node_size" {
  description = "Needs at least 2 vCPU and 4 GB of memory."
  type        = string
  default     = "Standard_B2ls_v2"
}

variable "node_count" {
  description = "Two nodes are needed to run the three environments and the monitoring."
  type        = number
  default     = 2
}
