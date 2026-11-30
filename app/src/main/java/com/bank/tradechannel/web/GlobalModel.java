package com.bank.tradechannel.web;

import com.bank.tradechannel.domain.txn.Customer;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** What every page's menu and top bar show: the customer acted for and the environment. */
@ControllerAdvice
class GlobalModel {
  private final CustomerProperties customer;
  private final WebProperties web;

  GlobalModel(CustomerProperties customer, WebProperties web) {
    this.customer = customer;
    this.web = web;
  }

  @ModelAttribute("customer")
  Customer customer() {
    return customer.toCustomer();
  }

  @ModelAttribute("environmentLabel")
  String environmentLabel() {
    return web.environmentLabel();
  }
}
