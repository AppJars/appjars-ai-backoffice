// Run against a fresh demo instance. This script has not yet completed in the restricted sandbox.
// Install Playwright outside the generated Vaadin package.json, then pass PLAYWRIGHT_MODULE.
import { createRequire } from 'node:module';
import { mkdir } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';
import path from 'node:path';
import assert from 'node:assert/strict';
const require=createRequire(import.meta.url);
const {chromium}=require(process.env.PLAYWRIGHT_MODULE || 'playwright');
const base=process.env.BASE_URL || 'http://localhost:8093';
const out=fileURLToPath(new URL('../docs/screenshots/',import.meta.url));
await mkdir(out,{recursive:true});
const browser=await chromium.launch({headless:true});
async function ready(page){await page.waitForFunction(()=>!document.querySelector('vaadin-connection-indicator[loading]'));await page.waitForTimeout(700);}
async function shot(page,name){await ready(page);await page.screenshot({path:path.join(out,name+'.png'),fullPage:true});}
async function login(name){
 const context=await browser.newContext({viewport:{width:1600,height:1000},deviceScaleFactor:1});
 const page=await context.newPage();page.setDefaultTimeout(20000);
 await page.goto(base+'/login');
 await page.locator('input[name="username"]').fill(name);
 await page.locator('input[name="password"]').fill(name);
 await page.getByRole('button',{name:/log in|sign in/i}).click();
 await page.getByText('Order workspace',{exact:true}).waitFor();await ready(page);return {context,page};
}
try {
 const {context,page}=await login('admin');
 assert(await page.getByText('Administration',{exact:true}).isVisible());
 await shot(page,'orders');
 await page.getByRole('textbox',{name:'Search orders'}).fill('TS-1041');await ready(page);
 assert(await page.getByText('1 orders',{exact:true}).isVisible());
 await page.getByRole('button',{name:'Open',exact:true}).click();
 await page.getByText('Order TS-1041',{exact:true}).waitFor();await shot(page,'order-detail');
 await page.getByRole('combobox',{name:'New status'}).click();
 await page.getByRole('option',{name:'PROCESSING',exact:true}).click();
 await page.getByRole('button',{name:'Save status',exact:true}).click();
 await page.getByText('Order TS-1041 updated',{exact:true}).waitFor();
 await page.goto(base+'/al/activitylog');await ready(page);
 await page.getByText(/Order TS-1041.*NEW.*PROCESSING.*actor=admin/).first().waitFor();
 await shot(page,'activity-log');
 await page.goto(base+'/cfg/system');await page.getByText('operations.priorityThreshold',{exact:true}).first().waitFor();
 await shot(page,'configuration');
 // Editing through the stock configuration dialog remains a manual acceptance check.
 await page.goto(base+'/dm/list');await ready(page);await shot(page,'dynamic-menu');
 await context.close();
 const support=await login('support');
 assert.equal(await support.page.getByText('Administration',{exact:true}).count(),0);
 await shot(support.page,'support-orders');
 for(const route of ['/um/users','/dm/list','/cfg/system','/al/activitylog']) {
  await support.page.goto(base+route);await ready(support.page);
  assert.match(await support.page.locator('body').innerText(),/denied|not permitted|not allowed|could not navigate/i);
 }
 await support.context.close();console.log('Browser checks passed; configuration editing and status/date filters still require manual verification.');
} finally {await browser.close();}
