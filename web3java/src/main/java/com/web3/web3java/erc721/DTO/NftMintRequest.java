package com.web3.web3java.erc721.DTO;

 public  class NftMintRequest {
    private String NFTname;
    private String NFTDescription;
    private String imageUrl;
    private String creatorAddress;

     public NftMintRequest(String NFTname, String NFTDescription, String imageUrl, String creatorAddress) {
         this.NFTname = NFTname;
         this.NFTDescription = NFTDescription;
         this.imageUrl = imageUrl;
         this.creatorAddress = creatorAddress;
     }

     public String getNFTname() {
         return NFTname;
     }

     public void setNFTname(String NFTname) {
         this.NFTname = NFTname;
     }

     public String getNFTdescription() {
         return NFTDescription;
     }

     public void setNFTdescription(String NFTdescription) {
         this.NFTDescription = NFTdescription;
     }

     public String getImageUrl() {
         return imageUrl;
     }

     public void setImageUrl(String imageUrl) {
         this.imageUrl = imageUrl;
     }

     public String getCreatorAddress() {
         return creatorAddress;
     }

     public void setCreatorAddress(String creatorAddress) {
         this.creatorAddress = creatorAddress;
     }
 }